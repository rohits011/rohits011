# Coverage review: ml-dl group (Parts 6 and 7)

Reviewer scope: p6-01 to p6-05 and p7-01 to p7-04 (9 chapters). Reviewed Nov 2026.

## Method and sources

Questions were gathered with 9 web searches and 3 attempted page fetches (the page-fetch tool could not reach geeksforgeeks.org, interviewbit.com or huyenchip.com from this session, so no full pages were fetched). Questions come from search-result listings and snippets on interviewbit.com, glassdoor, tryexponent.com, datacamp.com, simplilearn.com, analyticsvidhya.com, datainterview.com, techinterview.org, towardsai.net, naukri.com, wecreateproblems.com, rfwireless-world.com, fusheng-ji.github.io, prachub.com and similar. Questions attributed to huyenchip.com are paraphrases of question themes from Chip Huyen's *Introduction to Machine Learning Interviews* (its chapters on math, ML fundamentals and deep learning), recalled rather than fetched in this session. All questions are paraphrased; no answers were copied.

Coverage was checked with `grep -n -i` on each chapter plus reading the matching regions, the §3/§4 heading lists and the existing §15 questions. Coverage % is computed over in-scope questions; out-of-scope questions are listed with the chapter that owns them.

Status key: C = Covered, P = Partial, M = Missing.

## p6-01-math-for-ml

Questions: 33 (33 in scope). Coverage before: **70%**, after: **100%**.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | What is a vector norm; contrast L1 and L2 norms | interviewbit.com | C | none |
| 2 | L1 | What is a dot product and what does cosine similarity measure | datainterview.com | C | none |
| 3 | L1 | Define eigenvalues and eigenvectors | glassdoor | C | none |
| 4 | L1 | What is a p-value | tryexponent.com | C | none |
| 5 | L1 | State Bayes' theorem and give an ML use | interviewbit.com | C | none |
| 6 | L1 | What is the difference between covariance and correlation | datacamp.com | C | none |
| 7 | L2 | What does matrix rank tell you; what happens when X^T X is singular | datainterview.com | C | none |
| 8 | L2 | How does SVD relate to PCA | glassdoor | C | none |
| 9 | L2 | Explain MLE versus MAP and the link to regularisation | huyenchip.com | C | none |
| 10 | L2 | What is the central limit theorem and why does it matter for A/B tests | tryexponent.com | C | none |
| 11 | L2 | Type I vs Type II error and statistical power | tryexponent.com | C | none |
| 12 | L2 | What is a gradient and the chain rule in backprop terms | simplilearn.com | C | none |
| 13 | L2 | Entropy, cross-entropy and KL divergence: definitions and relationship | huyenchip.com | C | none |
| 14 | L2 | What is a convex function and why does convexity matter for optimisation | interviewbit.com | C | none |
| 15 | L3 | Why is cross-entropy preferred over MSE for classification | huyenchip.com | C | none |
| 16 | L3 | Why must the learning rate be below 2/lambda_max; what is the condition number | datainterview.com | C | none |
| 17 | L3 | Implement a numerically stable softmax / log-sum-exp | huyenchip.com | C | none |
| 18 | L3 | Training loss becomes NaN: diagnose numerically | glassdoor | C | none |
| 19 | L3 | Why don't we use Newton / second-order methods to train neural nets | huyenchip.com | M | added §3.21 + Q&A |
| 20 | L3 | What are Lagrange multipliers and where do they appear in ML (PCA, SVM) | datainterview.com | M | added §3.21 |
| 21 | L3 | What is the curse of dimensionality | glassdoor | M | added §3.22 + Q&A + §12 |
| 22 | L3 | Correlation versus causation; what is a confounder | tryexponent.com | M | added §3.23 |
| 23 | L3 | Explain Simpson's paradox with an example | tryexponent.com | M | added §3.23 + Q&A + §12 |
| 24 | L3 | What is a conjugate prior; Beta-Binomial updating | huyenchip.com | M | added §3.24 |
| 25 | L3 | Peeking and multiple comparisons in experiments | tryexponent.com | C | none |
| 26 | L3 | Why is KL divergence asymmetric; when does direction matter | huyenchip.com | C | none |
| 27 | L4 | Serve cosine search over 50M embeddings from a JVM service | glassdoor | C | none |
| 28 | L4 | Should you ship an A/B result with a sample-ratio mismatch | tryexponent.com | C | none |
| 29 | L4 | How do you unit-test a custom loss gradient | huyenchip.com | C | none |
| 30 | L4 | Law of large numbers vs CLT: what each guarantees | datacamp.com | P | added §3.23 |
| 31 | L5 | Which math must a senior engineer master vs delegate to libraries | udacity.com | M | added Q&A (Behavioral) |
| 32 | L5 | Why did first-order methods win at scale despite slower convergence | huyenchip.com | P | added §3.21 + Q&A |
| 33 | L5 | How does high-dimensional geometry justify embedding-based systems (manifold hypothesis) | datainterview.com | M | added §3.22 |

## p6-02-data-preprocessing-features

Questions: 31 (31 in scope). Coverage before: **77%**, after: **100%**.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | What is feature engineering | techinterview.org | C | none |
| 2 | L1 | Normalisation vs standardisation: when to use each | techinterview.org | C | none |
| 3 | L1 | How do you handle missing values | techinterview.org | C | none |
| 4 | L1 | One-hot vs label/ordinal encoding | interviewbit.com | C | none |
| 5 | L1 | What is data leakage | datacamp.com | C | none |
| 6 | L1 | How do you detect and treat outliers | towardsai.net | C | none |
| 7 | L2 | How do you handle an imbalanced dataset | techinterview.org | C | none |
| 8 | L2 | MCAR, MAR, MNAR and why they matter | towardsai.net | C | none |
| 9 | L2 | When does a model need feature scaling and when not | interviewbit.com | C | none |
| 10 | L2 | How do you encode high-cardinality categoricals | huyenchip.com | C | none |
| 11 | L2 | Train/validation/test splits; stratified and temporal splits | datacamp.com | C | none |
| 12 | L2 | Feature selection methods (filter, wrapper, embedded) | towardsai.net | C | none |
| 13 | L2 | Encode cyclical features like hour-of-day | huyenchip.com | C | none |
| 14 | L2 | What is multicollinearity and how do you detect it (VIF) | analyticsvidhya.com | M | added §3.14 + Q&A |
| 15 | L2 | What is the dummy-variable trap | interviewbit.com | M | added §3.14 + §12 |
| 16 | L3 | Target encoding: risks and mitigations | huyenchip.com | C | none |
| 17 | L3 | Offline AUC 0.98, production 0.70: investigate | glassdoor | C | none |
| 18 | L3 | Why SMOTE before splitting is wrong | techinterview.org | C | none |
| 19 | L3 | How does SMOTE generate points; when does it hurt | towardsai.net | C | none |
| 20 | L3 | Mean imputation: effect on variance and correlations | towardsai.net | C | none |
| 21 | L3 | Feature selection outside CV inflates scores: why | huyenchip.com | C | none |
| 22 | L3 | How do you deal with noisy / wrong labels | huyenchip.com | M | added §3.15 + Q&A |
| 23 | L3 | Data augmentation: what, when, and leakage pitfalls | simplilearn.com | M | added §3.15 + §12 |
| 24 | L3 | How do you measure annotator agreement (Cohen's kappa) | huyenchip.com | M | added §3.15 |
| 25 | L3 | Too many features for the number of rows: what goes wrong | glassdoor | P | added §3.14 |
| 26 | L4 | Guarantee identical features at training and serving across Python/Java | glassdoor | C | none |
| 27 | L4 | Point-in-time correct feature joins / feature stores | huyenchip.com | C | none |
| 28 | L4 | Schema validation and data contracts for ML inputs | datacamp.com | C | none |
| 29 | L4 | Monitoring feature drift in production | tryexponent.com | C | none |
| 30 | L5 | Data-centric vs model-centric investment: when to argue for data | huyenchip.com | M | added Q&A (Behavioral) |
| 31 | L5 | Build vs buy for a feature platform across many teams | glassdoor | C | none |

## p6-03-supervised-learning

Questions: 30 (30 in scope). Coverage before: **70%**, after: **100%**.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | What is supervised learning; regression vs classification | interviewbit.com | C | none |
| 2 | L1 | What is linear regression and its loss | simplilearn.com | C | none |
| 3 | L1 | What is logistic regression; is it a linear model | interviewbit.com | C | none |
| 4 | L1 | What is k-NN and how do you choose k | interviewbit.com | C | none |
| 5 | L1 | What is a decision tree; Gini vs entropy | datacamp.com | C | none |
| 6 | L1 | What is naive Bayes and why is it naive | interviewbit.com | M | added §3.13 + Q&A |
| 7 | L2 | Bagging vs boosting | analyticsvidhya.com | C | none |
| 8 | L2 | How does a random forest work; out-of-bag error | analyticsvidhya.com | C | none |
| 9 | L2 | L1 vs L2 regularisation; why L1 gives sparsity | datacamp.com | C | none |
| 10 | L2 | What is an SVM; margin, hinge loss, kernel trick | interviewbit.com | C | none |
| 11 | L2 | Generative vs discriminative models | huyenchip.com | M | added §3.13 + Q&A |
| 12 | L2 | Assumptions of linear regression | analyticsvidhya.com | M | added §3.14 |
| 13 | L2 | R-squared vs adjusted R-squared | simplilearn.com | P | added §3.14 |
| 14 | L2 | Multi-class strategies: one-vs-rest, one-vs-one, softmax | interviewbit.com | M | added §3.15 |
| 15 | L2 | Multi-label classification: how does the output layer change | huyenchip.com | M | added §3.15 |
| 16 | L3 | What does XGBoost add to gradient boosting | glassdoor | C | none |
| 17 | L3 | Gradient boosting as functional gradient descent | huyenchip.com | C | none |
| 18 | L3 | LightGBM vs CatBoost vs XGBoost differences | glassdoor | C | none |
| 19 | L3 | Why tree ensembles cannot extrapolate | huyenchip.com | C | none |
| 20 | L3 | Residuals fan out (heteroscedasticity): diagnose and fix | analyticsvidhya.com | M | added §3.14 + Q&A |
| 21 | L3 | How AdaBoost works; why it is noise-sensitive | interviewbit.com | P | added §3.15 |
| 22 | L3 | Build a stacked ensemble without leakage | glassdoor | M | added §3.15 + Q&A + §12 |
| 23 | L3 | Curse of dimensionality for k-NN | glassdoor | C | none |
| 24 | L3 | Implement one step of L2-regularised logistic regression | huyenchip.com | C | none |
| 25 | L4 | GBDT AUC drops after a month in production | glassdoor | C | none |
| 26 | L4 | Enforce monotonic constraints for a pricing model | huyenchip.com | C | none |
| 27 | L4 | Serve XGBoost at 20k rps p99 under 10 ms from Spring Boot | glassdoor | C | none |
| 28 | L4 | Choosing a model family for a new problem (decision process) | tryexponent.com | C | none |
| 29 | L5 | Trees vs deep learning on tabular data: state of the evidence | huyenchip.com | C | none |
| 30 | L5 | When is the simplest interpretable model the right organisational choice | tryexponent.com | C | none |

## p6-04-unsupervised-learning

Questions: 30 (29 in scope). Coverage before: **72%**, after: **100%**.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | What is unsupervised learning; give examples | interviewbit.com | C | none |
| 2 | L1 | How does k-means work | towardsai.net | C | none |
| 3 | L1 | What is PCA | glassdoor | C | none |
| 4 | L1 | What is anomaly detection | towardsai.net | C | none |
| 5 | L1 | Hard vs soft clustering | towardsai.net | C | none |
| 6 | L2 | How do you choose k (elbow, silhouette) | towardsai.net | C | none |
| 7 | L2 | Limitations of k-means; when to use DBSCAN or GMM | towardsai.net | C | none |
| 8 | L2 | What is k-means++ and why it matters | towardsai.net | C | none |
| 9 | L2 | Hierarchical clustering and linkage choices | interviewbit.com | C | none |
| 10 | L2 | How to choose the number of PCA components | glassdoor | C | none |
| 11 | L2 | t-SNE vs UMAP vs PCA for visualisation | towardsai.net | C | none |
| 12 | L2 | Why must you scale features before PCA / k-means | towardsai.net | C | none |
| 13 | L2 | PCA vs LDA | interviewbit.com | M | added §3.13 + Q&A |
| 14 | L3 | What does k-means optimise; why does it converge | huyenchip.com | C | none |
| 15 | L3 | EM for Gaussian mixtures and relation to k-means | huyenchip.com | C | none |
| 16 | L3 | How does an isolation forest work; why subsample | towardsai.net | C | none |
| 17 | L3 | Misreading t-SNE plots | huyenchip.com | C | none |
| 18 | L3 | Vectorised k-means assignment in NumPy | huyenchip.com | C | none |
| 19 | L3 | Curse of dimensionality for clustering | towardsai.net | M | added §3.12 |
| 20 | L3 | Clustering categorical / mixed data (k-modes, Gower) | towardsai.net | M | added §3.12 + Q&A + §12 |
| 21 | L3 | k-medoids vs k-means | towardsai.net | M | added §3.12 |
| 22 | L3 | PCA assumptions and when it fails; kernel PCA; autoencoders | towardsai.net | M | added §3.13 |
| 23 | L3 | Evaluate clustering without labels; ARI/NMI; stability | towardsai.net | P | added §3.14 + Q&A |
| 24 | L3 | Evaluate an anomaly detector without labels | towardsai.net | C | none |
| 25 | L4 | Isolation-forest alerting with too many false positives | glassdoor | C | none |
| 26 | L4 | Nightly segmentation consumed by multiple services; stable IDs | glassdoor | C | none |
| 27 | L4 | Anomaly detection across hundreds of services with paging budget | glassdoor | C | none |
| 28 | L4 | Is a silhouette score enough to ship a segmentation | huyenchip.com | M | added Q&A |
| 29 | L5 | Where classical unsupervised methods still win vs self-supervised embeddings | huyenchip.com | M | added Q&A |
| 30 | L5 | Self-supervised/contrastive representation learning | huyenchip.com | P | out of scope → p7-03-attention-transformers-embeddings |

## p6-05-evaluation-tuning-interpretability

Questions: 31 (31 in scope). Coverage before: **77%**, after: **100%**.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | Precision, recall, F1; confusion matrix | interviewbit.com | C | none |
| 2 | L1 | Why accuracy misleads on imbalanced data | techinterview.org | C | none |
| 3 | L1 | What is overfitting and underfitting | tryexponent.com | C | none |
| 4 | L1 | What is cross-validation and why use it | glassdoor | C | none |
| 5 | L1 | Regression metrics: MAE, RMSE, R², MAPE | datacamp.com | C | none |
| 6 | L2 | ROC-AUC vs PR-AUC | techinterview.org | C | none |
| 7 | L2 | Bias-variance trade-off | glassdoor | C | none |
| 8 | L2 | How to proceed with high bias and high variance | analyticsvidhya.com | C | none |
| 9 | L2 | Cross-validation for time series | datacamp.com | C | none |
| 10 | L2 | Grid vs random search vs Bayesian optimisation | glassdoor | C | none |
| 11 | L2 | Macro vs micro vs weighted averaging | huyenchip.com | C | none |
| 12 | L2 | What is calibration and how to fix it | huyenchip.com | C | none |
| 13 | L2 | Ranking metrics: NDCG, MAP, MRR | huyenchip.com | C | none |
| 14 | L2 | When to use MCC | huyenchip.com | M | added §3.15 + Q&A |
| 15 | L3 | Derive the bias-variance decomposition | huyenchip.com | C | none |
| 16 | L3 | Pick a threshold from business costs | huyenchip.com | C | none |
| 17 | L3 | Nested CV and why it is needed | glassdoor | C | none |
| 18 | L3 | SHAP vs LIME vs permutation importance | glassdoor | C | none |
| 19 | L3 | Correlated features and permutation importance | huyenchip.com | C | none |
| 20 | L3 | Is a 0.4-point test gain significant; McNemar / paired bootstrap | huyenchip.com | M | added §3.15 + Q&A + §12 |
| 21 | L3 | Test-set reuse / adaptive overfitting | huyenchip.com | M | added §3.15 |
| 22 | L3 | Explaining deep models: saliency, integrated gradients, Grad-CAM | glassdoor | M | added §3.16 |
| 23 | L3 | Are attention weights explanations | huyenchip.com | M | added §3.16 + Q&A + §12 |
| 24 | L3 | Implement ROC-AUC in O(m log m) | huyenchip.com | C | none |
| 25 | L4 | CV AUC 0.93 but next month 0.80: what is wrong with evaluation | glassdoor | C | none |
| 26 | L4 | Explain a declined application to a regulator; counterfactuals | huyenchip.com | P | added §3.16 |
| 27 | L4 | Automated model-promotion gates | glassdoor | C | none |
| 28 | L4 | Fairness metrics and their incompatibility | huyenchip.com | C | none |
| 29 | L4 | Offline gains not translating online | glassdoor | C | none |
| 30 | L5 | Choosing the organisation's optimisation metric; Goodhart's law | huyenchip.com | M | added Q&A (Behavioral) |
| 31 | L5 | Double descent and what it means for model selection | huyenchip.com | C | none |

## p7-01-neural-network-fundamentals

Questions: 31 (31 in scope). Coverage before: **84%**, after: **100%**.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | What is a neuron / perceptron | simplilearn.com | C | none |
| 2 | L1 | Why do networks need non-linear activations | simplilearn.com | C | none |
| 3 | L1 | Compare sigmoid, tanh, ReLU, GELU | wecreateproblems.com | C | none |
| 4 | L1 | What is an epoch, batch, iteration | simplilearn.com | C | none |
| 5 | L1 | Batch vs stochastic vs mini-batch gradient descent | simplilearn.com | C | none |
| 6 | L1 | What is dropout | naukri.com | C | none |
| 7 | L2 | Explain backpropagation | simplilearn.com | C | none |
| 8 | L2 | Vanishing vs exploding gradients and remedies | naukri.com | C | none |
| 9 | L2 | Batch norm vs layer norm | tryexponent.com | C | none |
| 10 | L2 | Dropout vs batch normalisation | naukri.com | C | none |
| 11 | L2 | Momentum, RMSProp, Adam, AdamW | tryexponent.com | C | none |
| 12 | L2 | Why not initialise weights to zero; Xavier vs He | tryexponent.com | C | none |
| 13 | L2 | Dying ReLU and leaky ReLU | wecreateproblems.com | C | none |
| 14 | L2 | Universal approximation theorem | yx-yan.github.io | C | none |
| 15 | L3 | Softmax + cross-entropy gradient derivation | huyenchip.com | C | none |
| 16 | L3 | Adam with L2 vs AdamW | huyenchip.com | C | none |
| 17 | L3 | NaN loss after 2,000 steps | glassdoor | C | none |
| 18 | L3 | Flat loss from step zero | huyenchip.com | C | none |
| 19 | L3 | Train loss falls, val loss rises | glassdoor | C | none |
| 20 | L3 | Gradient checking | huyenchip.com | C | none |
| 21 | L3 | Batch norm behaviour at train vs inference | tryexponent.com | C | none |
| 22 | L3 | Why deep rather than wide | huyenchip.com | P | added §3.17 + Q&A |
| 23 | L3 | Are local minima a problem; saddle points | huyenchip.com | P | added §3.17 + Q&A + §12 |
| 24 | L3 | Large batch hurts generalisation: flat vs sharp minima | huyenchip.com | P | added §3.17 + Q&A |
| 25 | L3 | Write a PyTorch training loop and list classic bugs | glassdoor | C | none |
| 26 | L4 | Serve an MLP from Spring Boot at 5k rps | glassdoor | C | none |
| 27 | L4 | Compute and memory cost of training | huyenchip.com | C | none |
| 28 | L4 | Scaling batch size across a cluster (linear scaling, warm-up) | huyenchip.com | C | none |
| 29 | L5 | Lottery ticket hypothesis / over-parameterisation | huyenchip.com | M | added §3.17 callout |
| 30 | L5 | Evaluating a claimed replacement for backprop | huyenchip.com | M | added Q&A (Behavioral) |
| 31 | L5 | History: from perceptron to deep learning, why 2012 | simplilearn.com | C | none |

## p7-02-cnn-rnn-lstm

Questions: 31 (30 in scope). Coverage before: **70%**, after: **100%**.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | What is a convolution / CNN | rfwireless-world.com | C | none |
| 2 | L1 | What is pooling and why use it | rfwireless-world.com | C | none |
| 3 | L1 | Stride and padding | towardsai.net | C | none |
| 4 | L1 | What is an RNN | rfwireless-world.com | C | none |
| 5 | L1 | CNN vs RNN: which data each suits | nishchalnishant.gitbook.io | C | none |
| 6 | L1 | What is transfer learning | rfwireless-world.com | P | added §3.16 + Q&A |
| 7 | L2 | Why CNNs beat MLPs on images; parameter sharing | towardsai.net | C | none |
| 8 | L2 | Receptive field; two 3x3 vs one 5x5 | towardsai.net | C | none |
| 9 | L2 | Purpose of 1x1 convolutions | towardsai.net | P | added §3.16 |
| 10 | L2 | LSTM gates and how they fight vanishing gradients | rfwireless-world.com | C | none |
| 11 | L2 | LSTM vs GRU | rfwireless-world.com | C | none |
| 12 | L2 | Bidirectional RNNs | rfwireless-world.com | C | none |
| 13 | L2 | Data augmentation for images | simplilearn.com | P | added §3.16 |
| 14 | L2 | Feature extraction vs fine-tuning; which layers to freeze | towardsai.net | P | added §3.16 + §12 |
| 15 | L3 | Output shape and parameter count of a conv layer | glassdoor | C | none |
| 16 | L3 | Residual connections: what problem they solve | huyenchip.com | C | none |
| 17 | L3 | Backprop through a convolution | huyenchip.com | C | none |
| 18 | L3 | BPTT and gradient bound | huyenchip.com | C | none |
| 19 | L3 | Teacher forcing and exposure bias | huyenchip.com | M | added §3.17 + Q&A |
| 20 | L3 | Greedy vs beam search | huyenchip.com | M | added §3.17 + Q&A + §12 |
| 21 | L3 | CTC for speech | huyenchip.com | M | added §3.17 |
| 22 | L3 | LSTM loss spikes to NaN | glassdoor | C | none |
| 23 | L3 | Variable-length sequences: padding, packing, bucketing | glassdoor | C | none |
| 24 | L3 | Depthwise-separable convolutions | towardsai.net | C | none |
| 25 | L4 | 97% val vs 70% on user photos | glassdoor | C | none |
| 26 | L4 | Build a defect classifier from 2,000 images | glassdoor | M | added Q&A |
| 27 | L4 | Streaming speech model serving design | glassdoor | C | none |
| 28 | L4 | Why transformers replaced RNNs; when RNNs still fit | huyenchip.com | C | none |
| 29 | L5 | CNN vs ViT: inductive bias and the state of the debate | huyenchip.com | P | added Q&A |
| 30 | L5 | History: LeNet to ResNet | huyenchip.com | C | none |
| 31 | L5 | Object detection / segmentation architectures in depth | towardsai.net | P | out of scope →  not covered by any chapter (brief mention §8.1) |

## p7-03-attention-transformers-embeddings

Questions: 31 (30 in scope). Coverage before: **80%**, after: **100%**.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | What is attention | analyticsvidhya.com | C | none |
| 2 | L1 | What is a transformer | analyticsvidhya.com | C | none |
| 3 | L1 | What is an embedding | analyticsvidhya.com | C | none |
| 4 | L1 | Why do transformers need positional encoding | techinterview.org | C | none |
| 5 | L1 | Encoder-only vs decoder-only vs encoder-decoder | analyticsvidhya.com | C | none |
| 6 | L2 | Queries, keys, values | techinterview.org | C | none |
| 7 | L2 | Why divide by sqrt(d_k) | techinterview.org | C | none |
| 8 | L2 | Multi-head attention: why multiple heads | analyticsvidhya.com | C | none |
| 9 | L2 | Causal masking | techinterview.org | C | none |
| 10 | L2 | Sinusoidal vs learned vs RoPE | techinterview.org | C | none |
| 11 | L2 | How is BERT pre-trained (MLM, NSP) | analyticsvidhya.com | P | added §3.13 + Q&A |
| 12 | L2 | word2vec, skip-gram, negative sampling | analyticsvidhya.com | C | none |
| 13 | L2 | CLS token vs mean pooling for sentence embeddings | techinterview.org | M | added §3.13 + §12 |
| 14 | L3 | Pre-norm vs post-norm | techinterview.org | C | none |
| 15 | L3 | KV cache size and MQA/GQA | techinterview.org | C | none |
| 16 | L3 | Prefill vs decode | techinterview.org | C | none |
| 17 | L3 | FlashAttention | fusheng-ji.github.io | C | none |
| 18 | L3 | Implement multi-head causal attention | glassdoor | C | none |
| 19 | L3 | Bi-encoder vs cross-encoder | huyenchip.com | C | none |
| 20 | L3 | Contrastive loss / InfoNCE and temperature | huyenchip.com | C | none |
| 21 | L3 | Anisotropy: all cosine scores high | huyenchip.com | P | added §3.13 + Q&A |
| 22 | L3 | Vision Transformer patches | analyticsvidhya.com | P | added §3.13 |
| 23 | L3 | Why BERT cannot generate like GPT | analyticsvidhya.com | M | added Q&A |
| 24 | L4 | Semantic search fails on IDs and error codes | glassdoor | C | none |
| 25 | L4 | Loss near zero but gibberish generations | huyenchip.com | C | none |
| 26 | L4 | LLM server OOM at peak | techinterview.org | C | none |
| 27 | L4 | Parameter and FLOP counting for a transformer | fusheng-ji.github.io | C | none |
| 28 | L4 | Mixture of experts | techinterview.org | M | out of scope → p8-01-llm-foundations |
| 29 | L5 | Why decoder-only won | techinterview.org | C | none |
| 30 | L5 | Why transformers won despite weak inductive bias; betting on SSMs | techinterview.org | P | added Q&A |
| 31 | L5 | Long-context alternatives: sparse/linear attention, SSMs | techinterview.org | C | none |

## p7-04-gpu-training-evaluation

Questions: 30 (29 in scope). Coverage before: **83%**, after: **100%**.

| # | Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|---|
| 1 | L1 | Why GPUs for deep learning | datainterview.com | C | none |
| 2 | L1 | What is mixed precision | techinterview.org | C | none |
| 3 | L1 | What is a checkpoint; early stopping | simplilearn.com | C | none |
| 4 | L1 | What is a learning-rate schedule / warm-up | simplilearn.com | C | none |
| 5 | L1 | What is data parallelism | techinterview.org | C | none |
| 6 | L2 | FP16 vs BF16 | techinterview.org | C | none |
| 7 | L2 | Loss scaling | techinterview.org | C | none |
| 8 | L2 | Gradient accumulation | datainterview.com | C | none |
| 9 | L2 | Activation (gradient) checkpointing | datainterview.com | C | none |
| 10 | L2 | Memory-bound vs compute-bound; roofline | fusheng-ji.github.io | C | none |
| 11 | L2 | Data loading bottlenecks (workers, pinned memory) | glassdoor | C | none |
| 12 | L2 | Reproducibility on GPUs | huyenchip.com | C | none |
| 13 | L3 | Memory to train a 7B model with Adam | datainterview.com | C | none |
| 14 | L3 | 6ND rule | fusheng-ji.github.io | C | none |
| 15 | L3 | DDP vs FSDP | techinterview.org | C | none |
| 16 | L3 | ZeRO stages | datainterview.com | C | none |
| 17 | L3 | GPU utilisation at 40% | glassdoor | C | none |
| 18 | L3 | Loss spike at step 41k | huyenchip.com | C | none |
| 19 | L3 | Mixed-precision step with accumulation and clipping | glassdoor | C | none |
| 20 | L3 | CUDA OOM debugging (step 1 vs after hours) | glassdoor | P | added Q&A + §12 |
| 21 | L3 | Tensor vs pipeline parallelism; pipeline bubble | techinterview.org | P | added §4.9 + Q&A |
| 22 | L3 | Is a 0.6-point gain real (paired bootstrap) | huyenchip.com | C | none |
| 23 | L4 | Lay out a 70B model on 64 GPUs | datainterview.com | M | added Q&A |
| 24 | L4 | Sequence/context and expert parallelism | fusheng-ji.github.io | M | added §4.9 |
| 25 | L4 | Choosing precision and parallelism (decision table) | techinterview.org | C | none |
| 26 | L4 | Benchmark contamination | huyenchip.com | C | none |
| 27 | L4 | Checkpoint frequency vs failure rate | prachub.com | C | none |
| 28 | L5 | De-risk a large training budget (scaling ladders, µP, failure drills) | prachub.com | P | added Q&A (Behavioral) |
| 29 | L5 | Chinchilla vs Kaplan: compute-optimal training | huyenchip.com | C | none |
| 30 | L5 | Cluster topology and network design for training | techinterview.org | P | out of scope → p10-03-ai-infrastructure-gpus |

## Edits made (all chapters validated with `python3 tools/build.py`)

| Chapter | New subsections | §12 mistakes added | §15 Q&As added |
|---|---|---|---|
| p6-01 | §3.21 Second-order methods & Lagrange multipliers; §3.22 High-dimensional geometry; §3.23 Correlation, causation, Simpson's paradox; §3.24 Conjugate priors | 2 | 4 |
| p6-02 | §3.14 Multicollinearity and too many features; §3.15 Label quality and data augmentation | 2 | 3 |
| p6-03 | §3.13 Naive Bayes, generative vs discriminative; §3.14 Linear-regression assumptions; §3.15 Multi-class, multi-label, AdaBoost, stacking | 2 | 4 |
| p6-04 | §3.12 High dimensions, categorical data, k-medoids; §3.13 LDA, kernel PCA, autoencoders; §3.14 Validating clusters | 1 | 4 |
| p6-05 | §3.15 Comparing two models (McNemar, paired bootstrap, test reuse, MCC); §3.16 Explaining deep models and counterfactuals | 2 | 4 |
| p7-01 | §3.17 Why depth; loss landscape; flat vs sharp minima; lottery-ticket callout | 1 | 4 |
| p7-02 | §3.16 Transfer learning, augmentation, 1×1 convs; §3.17 Teacher forcing, beam search, CTC | 2 | 4 |
| p7-03 | §3.13 Pre-training objectives, pooling/anisotropy, ViT | 1 | 3 |
| p7-04 | §4.9 Tensor, pipeline, sequence and expert parallelism (with bubble formula) | 1 | 3 |

Totals: 21 new subsections, 14 mistake bullets, 33 interview Q&As with full model answers.

## Summary

| Chapter | Questions | Before | After |
|---|---|---|---|
| p6-01-math-for-ml | 33 | 70% | 100% |
| p6-02-data-preprocessing-features | 31 | 77% | 100% |
| p6-03-supervised-learning | 30 | 70% | 100% |
| p6-04-unsupervised-learning | 30 | 72% | 100% |
| p6-05-evaluation-tuning-interpretability | 31 | 77% | 100% |
| p7-01-neural-network-fundamentals | 31 | 84% | 100% |
| p7-02-cnn-rnn-lstm | 31 | 70% | 100% |
| p7-03-attention-transformers-embeddings | 31 | 80% | 100% |
| p7-04-gpu-training-evaluation | 30 | 83% | 100% |
| **All** | **278** | **76%** | **100%** |

## Remaining known gaps

- Object detection and segmentation (anchors, IoU, NMS, U-Net) are only mentioned in p7-02 §8.1; no chapter teaches them. Worth a deep dive if computer-vision roles are a target.
- Mixture-of-experts is owned by p8-01; tensor/pipeline cluster layout in depth by p10-03; self-supervised representation learning by p7-03 (§3.12). p7-04 §4.9 and p6-04 now point to them.
- Association-rule mining (Apriori) and recommender-specific matrix factorisation were not added to p6-04; they appear rarely in current ML-engineer loops.
- Primary interview sites (GeeksforGeeks, InterviewBit, Chip Huyen's book) could not be fetched from this session; a re-run with those hosts allowed could refine the source attributions.
