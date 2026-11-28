# 219 — Phase 18: Laplace Differential Privacy & Budget Accounting

## 1. Mathematical Guarantee of $\epsilon$-Differential Privacy
Differential privacy provides a rigorous mathematical guarantee that the presence or absence of any single individual in a relief database cannot be reliably determined by an attacker observing query results.

A randomized algorithm $\mathcal{M}$ satisfies $\epsilon$-differential privacy if for all neighboring datasets $D, D'$ differing by at most one individual, and for all query outputs $S \subseteq \text{Range}(\mathcal{M})$:
$$\Pr[\mathcal{M}(D) \in S] \le e^\epsilon \Pr[\mathcal{M}(D') \in S]$$

## 2. Calibrated Laplace Mechanism
For counting queries $f(D)$ with $L_1$ global sensitivity $\Delta f = |f(D) - f(D')| = 1$:
$$\mathcal{M}(D) = f(D) + Y$$
where $Y \sim \text{Laplace}(0, b)$ with scale parameter $b = \frac{\Delta f}{\epsilon} = \frac{1}{\epsilon}$.

Inverse CDF sampling is used:
$$Y = -b \cdot \text{sgn}(U) \cdot \ln(1 - 2|U|), \quad U \sim \text{Uniform}(-0.5, 0.5)$$

Outputs are clamped to non-negative integers ($\ge 0$) because survivor counts cannot be negative.

## 3. Privacy Budget ($\epsilon$-Budget) Composition
Under sequential composition, if $k$ queries are performed with privacy parameters $\epsilon_1, \epsilon_2, \dots, \epsilon_k$, the total privacy loss is:
$$\epsilon_{\text{total}} = \sum_{i=1}^k \epsilon_i$$

`DifferentialPrivacyEngine` enforces a maximum budget limit (e.g., $\epsilon_{\text{max}} = 5.0$). When $\epsilon_{\text{total}} + \epsilon > \epsilon_{\text{max}}$, subsequent queries are rejected with `IllegalStateException`, preserving privacy bounds.
