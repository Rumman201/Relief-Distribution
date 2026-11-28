# 214 — Phase 17: Link Budget & Store-and-Forward Queue Architecture

## 1. L-Band Free Space Path Loss (FSPL) Modeling
`SatelliteLinkBudgetEstimator` calculates ground-to-satellite slant distance $d$ for Low Earth Orbit constellations ($h \approx 550\text{ km}$):
$$d = \sqrt{R_E^2 \sin^2\theta + 2 R_E h + h^2} - R_E \sin\theta$$
where $\theta$ is orbital elevation angle and $R_E = 6371\text{ km}$.
- At zenith ($\theta = 90^\circ$): $d = 550\text{ km}$, $\text{FSPL} \approx 151.5\text{ dB}$.
- At minimum elevation ($\theta = 15^\circ$): $d \approx 1518\text{ km}$, $\text{FSPL} \approx 160.3\text{ dB}$.

Link margin is computed with $+23\text{ dBm}$ handset transmit power, $+30\text{ dBi}$ satellite receiver gain, and $-118\text{ dBm}$ receiver sensitivity:
$$\text{Margin} = P_{tx} + G_{tx} + G_{rx} - \text{FSPL} - L_{atm} - S_{rx}$$
Transmissions require $\theta \ge 15^\circ$ and $\text{Margin} \ge +3.0\text{ dB}$.

## 2. Store-and-Forward Queue Mechanics
`SatelliteStoreAndForwardQueue`:
- Implements a bounded priority queue (default capacity: 200 packets).
- Orders packets strictly by urgency:
  1. `CRITICAL_SOS` (code 1)
  2. `HIGH_URGENCY` (code 2)
  3. `NORMAL_DISPATCH` (code 3)
  4. `ROUTINE_TELEMETRY` (code 4)
- When capacity is reached, automatically evicts the lowest-priority packet to preserve buffer space for emergency survivor signals.
