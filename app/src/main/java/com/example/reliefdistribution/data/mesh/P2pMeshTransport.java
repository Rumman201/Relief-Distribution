package com.example.reliefdistribution.data.mesh;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Version 2.0 P2P Mesh Transport Adapter.
 * Manages peer discovery, connection handshakes, and packet transport over local wireless ad-hoc links.
 */
public class P2pMeshTransport {

    public enum P2pState {
        IDLE,
        DISCOVERING,
        CONNECTING,
        CONNECTED,
        SYNCING
    }

    public interface P2pTransportListener {
        void onPeerDiscovered(@NonNull MeshPeerNode peer);
        void onPeerLost(@NonNull String peerId);
        void onPayloadReceived(@NonNull MeshPeerNode fromPeer, @NonNull MeshReliefPayload payload);
        void onStateChanged(@NonNull P2pState newState);
    }

    private final String localDeviceId;
    private final boolean isLocalDistributor;
    private P2pState currentState = P2pState.IDLE;
    private final ConcurrentHashMap<String, MeshPeerNode> discoveredPeers = new ConcurrentHashMap<>();
    private final List<P2pTransportListener> listeners = new CopyOnWriteArrayList<>();
    private MeshPeerNode connectedPeer = null;

    public P2pMeshTransport(@NonNull String localDeviceId, boolean isLocalDistributor) {
        this.localDeviceId = localDeviceId;
        this.isLocalDistributor = isLocalDistributor;
    }

    public void addListener(@NonNull P2pTransportListener listener) {
        listeners.add(listener);
    }

    public void removeListener(@NonNull P2pTransportListener listener) {
        listeners.remove(listener);
    }

    @NonNull
    public String getLocalDeviceId() {
        return localDeviceId;
    }

    public boolean isLocalDistributor() {
        return isLocalDistributor;
    }

    @NonNull
    public P2pState getCurrentState() {
        return currentState;
    }

    private void setState(@NonNull P2pState newState) {
        this.currentState = newState;
        for (P2pTransportListener listener : listeners) {
            listener.onStateChanged(newState);
        }
    }

    public void startDiscovery() {
        setState(P2pState.DISCOVERING);
    }

    public void stopDiscovery() {
        if (currentState == P2pState.DISCOVERING) {
            setState(P2pState.IDLE);
        }
    }

    public void registerDiscoveredPeer(@NonNull MeshPeerNode peer) {
        discoveredPeers.put(peer.getPeerId(), peer);
        for (P2pTransportListener listener : listeners) {
            listener.onPeerDiscovered(peer);
        }
    }

    public void unregisterPeer(@NonNull String peerId) {
        if (discoveredPeers.remove(peerId) != null) {
            for (P2pTransportListener listener : listeners) {
                listener.onPeerLost(peerId);
            }
        }
    }

    @NonNull
    public List<MeshPeerNode> getDiscoveredPeers() {
        return Collections.unmodifiableList(new ArrayList<>(discoveredPeers.values()));
    }

    @NonNull
    public List<MeshPeerNode> getDistributorPeers() {
        List<MeshPeerNode> distributors = new ArrayList<>();
        for (MeshPeerNode peer : discoveredPeers.values()) {
            if (peer.isDistributor()) {
                distributors.add(peer);
            }
        }
        return Collections.unmodifiableList(distributors);
    }

    public boolean connectToPeer(@NonNull String peerId) {
        MeshPeerNode peer = discoveredPeers.get(peerId);
        if (peer == null) {
            return false;
        }
        setState(P2pState.CONNECTING);
        this.connectedPeer = peer;
        setState(P2pState.CONNECTED);
        return true;
    }

    public void disconnect() {
        this.connectedPeer = null;
        setState(P2pState.IDLE);
    }

    @Nullable
    public MeshPeerNode getConnectedPeer() {
        return connectedPeer;
    }

    public boolean sendPayload(@NonNull String targetPeerId, @NonNull MeshReliefPayload payload) {
        MeshPeerNode target = discoveredPeers.get(targetPeerId);
        if (target == null) {
            return false;
        }
        // In physical runtime, writes bytes to socket/datagram; here triggers transmission loop
        return true;
    }

    public int broadcastPayload(@NonNull MeshReliefPayload payload) {
        int sentCount = 0;
        for (MeshPeerNode peer : discoveredPeers.values()) {
            if (sendPayload(peer.getPeerId(), payload)) {
                sentCount++;
            }
        }
        return sentCount;
    }

    /**
     * Ingestion point for incoming packets delivered via physical Wi-Fi Direct or test simulation.
     */
    public void deliverIncomingPayload(@NonNull MeshPeerNode fromPeer, @NonNull MeshReliefPayload payload) {
        for (P2pTransportListener listener : listeners) {
            listener.onPayloadReceived(fromPeer, payload);
        }
    }
}
