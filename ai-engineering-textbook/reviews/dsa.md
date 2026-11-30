# Coverage review: Part 3 (DSA), group `dsa`

Chapters reviewed: `p3-01` to `p3-08` (all eight Part 3 chapters).
Reviewer date: 2026-11-30.

## Method and sources

- **Research.** I ran 6 web searches covering the Blind 75 and NeetCode 150 lists, GeeksforGeeks and InterviewBit hashing and data-structure lists, DP, graphs, and staff-level coding expectations. Page fetches of `neetcode.io`, `leetcode.com` and `interviewbit.com` failed because those hosts are outside this session's allowed network. To fetch them, they must be allowed in the environment's network settings.
- **How the banks were built.** Problem names come from the search-result snippets plus the widely published Blind 75 / NeetCode 150 lists, which are attributed to `leetcode.com` (the Blind 75 discuss post and lists) or `neetcode.io`. Conceptual and senior/staff questions are attributed to the domains that surfaced them: `geeksforgeeks.org`, `interviewbit.com`, `techinterview.org`, `designgurus.io`, `interviewing.io`, `staffeng.com`/`lethain.com` and `algomaster.io`. Every question is paraphrased.
- **How coverage was judged.** For a coding problem, "covered" means the chapter teaches the pattern **and** solves that problem or a clearly equivalent one. For a conceptual question, it means a reader of this chapter alone could give a strong answer at that level. Partial counts as not covered in the percentages.
- **New code.** Every new solution is Java 21. Each was compiled with `javac 21.0.13` and run against assertion-based tests before insertion. The full-class solutions were also re-extracted from the HTML, unescaped, recompiled and run. One bug was caught this way: in the Twitter design, unfollow called `remove` on an immutable `Set.of()`; it was fixed before insertion.
- **Validation.** `python3 tools/build.py` passes for all eight chapters.

Status key: C = Covered, P = Partial, M = Missing.

---

## p3-01 Complexity, Arrays & Hashing

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What do O, Ω and Θ mean, and what is being counted? | geeksforgeeks.org | C | none |
| L1 | What is a hash table and why is lookup fast? | interviewbit.com | C | none |
| L1 | Array vs dynamic array (ArrayList): costs of each operation | geeksforgeeks.org | C | none |
| L1 | Two Sum (indices of a pair hitting a target) | leetcode.com (Blind 75) | C | none |
| L1 | Contains Duplicate | leetcode.com (Blind 75) | C | none |
| L1 | Valid Anagram | leetcode.com (Blind 75) | C | none |
| L1 | Valid Palindrome | neetcode.io | C | none |
| L2 | How does HashMap.put/get work internally? | interviewbit.com | C | none |
| L2 | Why is HashMap lookup "O(1)" only expected/amortized? | geeksforgeeks.org | C | none |
| L2 | Load factor and resizing: what happens and why 0.75 | interviewbit.com | C | none |
| L2 | Chaining vs open addressing | geeksforgeeks.org | C | none |
| L2 | Group Anagrams | leetcode.com (Blind 75) | C | none |
| L2 | Top K Frequent Elements | leetcode.com (Blind 75) | C | out of scope → p3-04 (D2 solves it) |
| L2 | Product of Array Except Self | leetcode.com (Blind 75) | C | none |
| L2 | Longest Consecutive Sequence | leetcode.com (Blind 75) | C | none |
| L2 | Valid Sudoku (validate a partial board) | neetcode.io | M | added §14.1 A8 |
| L2 | Encode and Decode Strings | leetcode.com (Blind 75) | M | added §14.3 C7 |
| L2 | Subarray Sum Equals K | geeksforgeeks.org | C | none |
| L2 | Range sums with prefix arrays | geeksforgeeks.org | C | none |
| L2 | String immutability, StringBuilder, concatenation cost | interviewbit.com | C | none |
| L3 | equals/hashCode contract; mutable keys in a map | interviewbit.com | C | none |
| L3 | Java 8 tree bins and hash-flooding defence | geeksforgeeks.org | C | none |
| L3 | ConcurrentHashMap internals (JDK 8+) | interviewbit.com | C | none |
| L3 | Prove dynamic-array append is amortized O(1) | techinterview.org | C | none |
| L3 | Apply the master theorem to a recurrence | geeksforgeeks.org | C | none |
| L3 | KMP / Rabin–Karp: why worst-case linear | geeksforgeeks.org | C | none |
| L3 | Majority Element in O(1) space (Boyer–Moore) | geeksforgeeks.org | M | added §14.1 A9 |
| L3 | First Missing Positive in O(n) time, O(1) space | neetcode.io | M | added §14.1 A10 |
| L3 | Python dict vs Java HashMap internals | interviewbit.com | C | none |
| L3 | Why power-of-two capacities in HashMap | geeksforgeeks.org | C | none |
| L4 | Defending a public API against hash flooding | techinterview.org | C | none |
| L4 | GC/latency problems from a huge in-memory HashMap | designgurus.io | C | none |
| L4 | Estimating memory footprint of maps at scale | designgurus.io | C | none |
| L4 | Diagnosing a batch job that went quadratic | interviewing.io | C | none |
| L5 | History: Knuth's analysis to Swiss tables | staffeng.com | C | none |
| L5 | P vs NP, NP-hardness, and what to do when a requested "optimal" problem is NP-hard | designgurus.io | M | added §3.16 + §15 Q&A (Scenario) |
| L5 | Evaluating a new hash-table design (Swiss tables, Go 1.24 maps) | lethain.com | C | none |

**Coverage:** before 32/37 (86%) → after 37/37 (100%).
**Remaining gaps:** none in scope.

## p3-02 Linked Lists, Stacks & Queues

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Array vs linked list trade-offs | geeksforgeeks.org | C | none |
| L1 | Stack vs queue; LIFO vs FIFO uses | interviewbit.com | C | none |
| L1 | Reverse Linked List | leetcode.com (Blind 75) | C | none |
| L1 | Valid Parentheses | leetcode.com (Blind 75) | C | none |
| L1 | Linked List Cycle | leetcode.com (Blind 75) | C | none |
| L1 | Middle of a linked list | geeksforgeeks.org | C | none |
| L2 | Merge Two Sorted Lists | leetcode.com (Blind 75) | C | none |
| L2 | Remove Nth Node From End | leetcode.com (Blind 75) | C | none |
| L2 | Min Stack | neetcode.io | C | none |
| L2 | Queue using two stacks | geeksforgeeks.org | C | none |
| L2 | Evaluate Reverse Polish Notation | neetcode.io | C | none |
| L2 | Daily Temperatures | neetcode.io | C | none |
| L2 | Reorder List | leetcode.com (Blind 75) | C | none |
| L2 | Add Two Numbers | neetcode.io | C | none |
| L2 | Copy List with Random Pointer | neetcode.io | C | none |
| L2 | Why ArrayDeque over Stack/LinkedList | interviewbit.com | C | none |
| L2 | Palindrome linked list in O(1) space | geeksforgeeks.org | C | none |
| L3 | LRU Cache with O(1) operations | leetcode.com (Blind 75) | C | none |
| L3 | Prove Floyd's cycle-entry argument | techinterview.org | C | none |
| L3 | Find the Duplicate Number (read-only, O(1) space) | neetcode.io | P (prose mention only) | added §14.1 A8 |
| L3 | Car Fleet | neetcode.io | M | added §14.3 C8 |
| L3 | Largest Rectangle in Histogram | neetcode.io | C | none |
| L3 | Sliding Window Maximum | neetcode.io | C | none |
| L3 | Reverse Nodes in k-Group | neetcode.io | C | none |
| L3 | Merge k Sorted Lists | leetcode.com (Blind 75) | C | out of scope → p3-04 D4 (solved there) |
| L3 | Basic Calculator (infix with parentheses) | geeksforgeeks.org | C | none |
| L3 | Make an LRU cache thread-safe | designgurus.io | C | none |
| L4 | Unbounded executor queue causes OOM; backpressure | designgurus.io | C | none |
| L4 | Why ForkJoinPool uses owner-LIFO / thief-FIFO deques | interviewing.io | C | none |
| L4 | Exact vs approximate LRU (Redis), W-TinyLFU | algomaster.io | C | none |
| L4 | Ring buffers and the LMAX Disruptor | lethain.com | C | none |
| L5 | Lock-free queues (Michael–Scott): when worth it | staffeng.com | C | none |
| L5 | History of stack-based evaluation | staffeng.com | C | none |

**Coverage:** before 31/33 (94%) → after 33/33 (100%).
**Remaining gaps:** none in scope.

## p3-03 Sorting, Binary Search, Two Pointers & Sliding Window

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Binary search and its preconditions | geeksforgeeks.org | C | none |
| L1 | What is a stable sort and why it matters | interviewbit.com | C | none |
| L1 | Insertion vs merge sort costs | geeksforgeeks.org | C | none |
| L1 | Two Sum II (sorted input) | neetcode.io | C | none |
| L1 | Valid Palindrome with two pointers | leetcode.com (Blind 75) | C | covered in p3-01 C1 |
| L1 | Move Zeroes | geeksforgeeks.org | C | none |
| L2 | How does TimSort work? | geeksforgeeks.org | C | none |
| L2 | Quicksort vs merge sort: when to choose each | interviewbit.com | C | none |
| L2 | Search Insert Position / lower bound | neetcode.io | C | none |
| L2 | Search in Rotated Sorted Array | leetcode.com (Blind 75) | C | none |
| L2 | Find Minimum in Rotated Sorted Array | leetcode.com (Blind 75) | C | none |
| L2 | Koko Eating Bananas (binary search on the answer) | neetcode.io | C (equivalent: Capacity To Ship) | none |
| L2 | Container With Most Water | leetcode.com (Blind 75) | C | none |
| L2 | 3Sum | leetcode.com (Blind 75) | C | none |
| L2 | Longest Substring Without Repeating Characters | leetcode.com (Blind 75) | C | none |
| L2 | Best Time to Buy and Sell Stock (one transaction) | leetcode.com (Blind 75) | M | added §14.3 C7 |
| L2 | Sort Colors (Dutch flag) | geeksforgeeks.org | C | none |
| L2 | Kth Largest Element | neetcode.io | C | none |
| L3 | Why Java sorts int[] and Object[] differently | interviewbit.com | C | none |
| L3 | Comparison lower bound; how radix/counting escape it | geeksforgeeks.org | C | none |
| L3 | Minimum Window Substring | leetcode.com (Blind 75) | C | none |
| L3 | Longest Repeating Character Replacement | leetcode.com (Blind 75) | C | none |
| L3 | Permutation in String | neetcode.io | C | none |
| L3 | Trapping Rain Water | neetcode.io | C | none |
| L3 | Median of Two Sorted Arrays | neetcode.io | C | none |
| L3 | The mid-overflow bug in binary search | techinterview.org | C | none |
| L3 | "Comparison method violates its general contract" | interviewing.io | C | none |
| L3 | Search a 2D Matrix | neetcode.io | C | covered in p3-08 C4 |
| L3 | Time Based Key-Value Store | neetcode.io | C | covered in p3-08 E3 |
| L4 | Sorting 200M rows OOMs: external sort options | designgurus.io | C | none |
| L4 | How databases and LSM stores combine sorting and binary search | algomaster.io | C | none |
| L4 | Find the max sustainable QPS with the fewest load tests | interviewing.io | C | none |
| L5 | Evolution of library sorts (TimSort bug, powersort, pdqsort) | lethain.com | C | none |

**Coverage:** before 32/33 (97%) → after 33/33 (100%).
**Remaining gaps:** none.

## p3-04 Trees, Heaps & Tries

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Tree vocabulary and the four traversals | geeksforgeeks.org | C | none |
| L1 | What is a BST? | interviewbit.com | C | none |
| L1 | What is a heap / priority queue? | interviewbit.com | C | none |
| L1 | What is a trie? | geeksforgeeks.org | C | none |
| L1 | Maximum Depth of Binary Tree | leetcode.com (Blind 75) | C | none |
| L1 | Invert Binary Tree | leetcode.com (Blind 75) | M | added §14.1 A9 |
| L1 | Same Tree | leetcode.com (Blind 75) | M | added §14.1 A10 |
| L2 | Level Order Traversal | leetcode.com (Blind 75) | C | none |
| L2 | Diameter of Binary Tree | neetcode.io | C | none |
| L2 | Balanced Binary Tree | neetcode.io | C | none |
| L2 | Subtree of Another Tree | leetcode.com (Blind 75) | M | added §14.1 A10 (with an O(m+n) follow-up) |
| L2 | LCA of a BST | leetcode.com (Blind 75) | C | none |
| L2 | Binary Tree Right Side View | neetcode.io | C | none |
| L2 | Validate BST | leetcode.com (Blind 75) | C | none |
| L2 | Kth Smallest in a BST | leetcode.com (Blind 75) | C | none |
| L2 | Kth Largest Element in a Stream | neetcode.io | P (array version only) | added §14.4 D8 |
| L2 | Last Stone Weight | neetcode.io | M | added §14.4 D8 |
| L2 | K Closest Points to Origin | neetcode.io | M | added §14.4 D7 |
| L2 | Implement Trie | leetcode.com (Blind 75) | C | none |
| L2 | Top K Frequent Elements | leetcode.com (Blind 75) | C | none |
| L3 | Construct tree from preorder and inorder | leetcode.com (Blind 75) | M | added §14.1 A11 |
| L3 | Count Good Nodes | neetcode.io | M | added §14.1 A12 |
| L3 | Binary Tree Maximum Path Sum | leetcode.com (Blind 75) | C | none |
| L3 | Serialize and Deserialize | leetcode.com (Blind 75) | C | none |
| L3 | Find Median from Data Stream | leetcode.com (Blind 75) | C | none |
| L3 | Merge k Sorted Lists | leetcode.com (Blind 75) | C | none |
| L3 | Word Search II | leetcode.com (Blind 75) | C | none |
| L3 | Design Add and Search Words | leetcode.com (Blind 75) | C | none |
| L3 | Why heapify is O(n) | geeksforgeeks.org | C | none |
| L3 | Why TreeMap is red-black rather than AVL | interviewbit.com | C | none |
| L3 | Iterative and Morris traversals | geeksforgeeks.org | C | none |
| L4 | Autocomplete for 50M catalogue items | designgurus.io | C | none |
| L4 | Top-10 queries from a 100 GB log with 8 GB RAM | interviewing.io | C | none |
| L4 | StackOverflowError walking a hierarchy in production | techinterview.org | C | none |
| L4 | Why databases use B-trees | algomaster.io | C | none |
| L5 | Trie vs radix tree vs FST (Lucene) | lethain.com | C | none |
| L5 | History from Huffman to red-black trees in the JDK | staffeng.com | C | none |

**Coverage:** before 29/37 (78%) → after 37/37 (100%).
**Remaining gaps:** segment trees and Fenwick trees for "range sum with updates" (GeeksforGeeks-style) are only named, in p3-04 §11.1 and p3-01 §11.4. They are not in Blind 75 or NeetCode 150, so I left this as a known gap. A future edit could add a Fenwick tree to p3-04 §7 if the book wants GfG/competitive coverage.

## p3-05 Graphs

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Adjacency list vs matrix | geeksforgeeks.org | C | none |
| L1 | BFS vs DFS: when to use each | techinterview.org | C | none |
| L1 | Number of Islands | leetcode.com (Blind 75) | C | none |
| L1 | Flood Fill | geeksforgeeks.org | C | none |
| L2 | Clone Graph | leetcode.com (Blind 75) | C | none |
| L2 | Max Area of Island | neetcode.io | C | none |
| L2 | Pacific Atlantic Water Flow | leetcode.com (Blind 75) | C | none |
| L2 | Surrounded Regions | neetcode.io | C | none |
| L2 | Rotting Oranges | neetcode.io | C | none |
| L2 | Walls and Gates (multi-source BFS) | neetcode.io | C (equivalent: B2 nearest zero) | none |
| L2 | Course Schedule | leetcode.com (Blind 75) | C | none |
| L2 | Course Schedule II | neetcode.io | C | none |
| L2 | Graph Valid Tree | leetcode.com (Blind 75) | C | none |
| L2 | Number of Connected Components | leetcode.com (Blind 75) | C | none |
| L2 | Redundant Connection | neetcode.io | C | none |
| L2 | Is Graph Bipartite | geeksforgeeks.org | C | none |
| L3 | Word Ladder | neetcode.io | C | none |
| L3 | Network Delay Time (Dijkstra) | neetcode.io | C | none |
| L3 | Why Dijkstra fails on negative weights | techinterview.org | C | none |
| L3 | Cheapest Flights Within K Stops | neetcode.io | C | none |
| L3 | Min Cost to Connect All Points (MST) | neetcode.io | C | none |
| L3 | Swim in Rising Water | neetcode.io | C | none |
| L3 | Alien Dictionary | leetcode.com (Blind 75) | C | none |
| L3 | Reconstruct Itinerary (Euler path) | neetcode.io | M | added §3.11 + §14.3 C8 |
| L3 | Critical Connections (bridges) | techinterview.org | P (named only) | added §3.11 + §14.1 A8 |
| L3 | Strongly connected components | techinterview.org | P (named only) | added §3.11 + §15 Q&A with Kosaraju code |
| L3 | Union-find and its complexity | algomaster.io | C | none |
| L3 | Kruskal vs Prim | geeksforgeeks.org | C | none |
| L3 | Cycle detection: directed vs undirected | techinterview.org | C | none |
| L3 | Accounts Merge | geeksforgeeks.org | C | none |
| L4 | Scheduler for a 100k-target monorepo CI | designgurus.io | C | none |
| L4 | Route planning slowed at 5M vertices | interviewing.io | C | none |
| L4 | Deadlock detection across services | lethain.com | C | none |
| L4 | In-memory graph vs graph database | algomaster.io | C | none |
| L5 | Max-flow/min-cut and bipartite matching: recognising them | techinterview.org | M | added §3.11 |
| L5 | History: Königsberg to link-state routing | staffeng.com | C | none |
| L5 | Authorisation as graph reachability (Zanzibar) | lethain.com | C | none |

**Coverage:** before 33/37 (89%) → after 37/37 (100%).
**Remaining gaps:** max flow is explained but not implemented, which is deliberate because coding rounds rarely ask for it. A* is discussed but has no exercise.

## p3-06 Recursion, Backtracking & Greedy

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | Anatomy of recursion: base case, progress | geeksforgeeks.org | C | none |
| L1 | What is backtracking? | interviewbit.com | C | none |
| L1 | What is a greedy algorithm? | interviewbit.com | C | none |
| L1 | Pow(x, n) | neetcode.io | C | none |
| L2 | Subsets | neetcode.io | C | none |
| L2 | Permutations | neetcode.io | C | none |
| L2 | Combination Sum | leetcode.com (Blind 75) | C | none |
| L2 | Letter Combinations of a Phone Number | neetcode.io | C | none |
| L2 | Generate Parentheses | neetcode.io | C | none |
| L2 | Jump Game | leetcode.com (Blind 75) | C | none |
| L2 | Partition Labels | neetcode.io | C | none |
| L2 | Non-overlapping Intervals | leetcode.com (Blind 75) | C | none |
| L2 | Best Time to Buy and Sell Stock II | geeksforgeeks.org | C | none |
| L2 | Recursion vs iteration trade-offs | interviewbit.com | C | none |
| L3 | Subsets II | neetcode.io | C | none |
| L3 | Combination Sum II | neetcode.io | C | none |
| L3 | Palindrome Partitioning | neetcode.io | C | none |
| L3 | Word Search | leetcode.com (Blind 75) | C | none |
| L3 | N-Queens | neetcode.io | C | none |
| L3 | Jump Game II | neetcode.io | C | none |
| L3 | Gas Station | neetcode.io | C | none |
| L3 | Task Scheduler | neetcode.io | C | none |
| L3 | Hand of Straights | neetcode.io | M | added §14.5 E8 |
| L3 | Valid Parenthesis String | neetcode.io | M | added §14.5 E9 |
| L3 | Maximum Subarray (Kadane) | leetcode.com (Blind 75) | C | covered in p3-07 §7.1 and cross-referenced from p3-03 C7 |
| L3 | Tail recursion and the JVM | interviewbit.com | C | none |
| L3 | How to prove a greedy algorithm correct | techinterview.org | C | none |
| L3 | When greedy fails and how to tell | techinterview.org | C | none |
| L3 | Partition to K Equal Sum Subsets | geeksforgeeks.org | C | none |
| L3 | Sudoku / constraint search with pruning | geeksforgeeks.org | C | none |
| L4 | Regex CPU spike (ReDoS) | designgurus.io | C | none |
| L4 | Plugin dependency resolver with version ranges | lethain.com | C | none |
| L4 | Greedy placement in Kubernetes | algomaster.io | C | none |
| L5 | Matroids: when greedy is always optimal | staffeng.com | C | none |
| L5 | History: recursive functions to matroids | staffeng.com | C | none |

**Coverage:** before 33/35 (94%) → after 35/35 (100%).
**Remaining gaps:** Merge Triplets to Form Target (NeetCode) is not solved. It is a minor greedy filter, already taught by E5/E6-style reasoning.

## p3-07 Dynamic Programming

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | What is DP: overlapping subproblems and optimal substructure | geeksforgeeks.org | C | none |
| L1 | Memoisation vs tabulation | techinterview.org | C | none |
| L1 | Climbing Stairs | leetcode.com (Blind 75) | C | none |
| L1 | Fibonacci, naive vs memoised | geeksforgeeks.org | C | none |
| L2 | Min Cost Climbing Stairs | neetcode.io | C | none |
| L2 | House Robber | leetcode.com (Blind 75) | C | none |
| L2 | House Robber II | leetcode.com (Blind 75) | C | none |
| L2 | Coin Change | leetcode.com (Blind 75) | C | none |
| L2 | Unique Paths | leetcode.com (Blind 75) | C | none |
| L2 | Decode Ways | leetcode.com (Blind 75) | C | none |
| L2 | Word Break | leetcode.com (Blind 75) | C | none |
| L2 | Maximum Product Subarray | leetcode.com (Blind 75) | C | none |
| L2 | Longest Palindromic Substring | leetcode.com (Blind 75) | C | none |
| L2 | Palindromic Substrings (count) | leetcode.com (Blind 75) | P (only longest solved) | added §14.4 D8 |
| L2 | Longest Increasing Subsequence | leetcode.com (Blind 75) | C | none |
| L2 | Partition Equal Subset Sum | neetcode.io | C | none |
| L2 | Longest Common Subsequence | leetcode.com (Blind 75) | C | none |
| L2 | Coin Change II (count ways) | neetcode.io | C | none |
| L2 | Target Sum | neetcode.io | C | none |
| L3 | Edit Distance with reconstruction and less memory | techinterview.org | C | none |
| L3 | LIS in O(n log n): why patience sorting works | techinterview.org | C | none |
| L3 | Stock with cooldown (state machine) | neetcode.io | C | none |
| L3 | Interleaving String | neetcode.io | C | none |
| L3 | Distinct Subsequences | neetcode.io | C | none |
| L3 | Longest Increasing Path in a Matrix | neetcode.io | C | none |
| L3 | Burst Balloons | neetcode.io | C | none |
| L3 | Regular Expression Matching | neetcode.io | C | none |
| L3 | Why O(nW) knapsack is pseudo-polynomial | geeksforgeeks.org | C | none |
| L3 | Bitmask DP / Held–Karp | geeksforgeeks.org | C | none |
| L3 | Memoised recursion overflows the stack in production | interviewing.io | C | none |
| L3 | DP vs greedy vs backtracking: how to decide | igotanoffer.com | C | none |
| L4 | Designing a config diff view | designgurus.io | C | none |
| L4 | DP in query optimisers (join order) | algomaster.io | C | none |
| L5 | History: Bellman at RAND to diff tools | staffeng.com | C | none |
| L5 | When recursive structure does not give a valid DP | lethain.com | C | none |

**Coverage:** before 34/35 (97%) → after 35/35 (100%).
**Remaining gaps:** none in scope. Digit DP is not covered; it is rarely asked outside competitive programming.

## p3-08 Problem-Solving Playbook (intervals, bits, matrix, design, randomised)

| Level | Question (paraphrased) | Source | Before | Action |
|---|---|---|---|---|
| L1 | How do you approach an unseen problem? | interviewing.io | C | none |
| L1 | Single Number | neetcode.io | C | none |
| L1 | Number of 1 Bits | leetcode.com (Blind 75) | C | none |
| L1 | Missing Number | leetcode.com (Blind 75) | C | none |
| L2 | Merge Intervals | leetcode.com (Blind 75) | C | none |
| L2 | Insert Interval | leetcode.com (Blind 75) | C | none |
| L2 | Meeting Rooms I and II | leetcode.com (Blind 75) | C | none |
| L2 | Non-overlapping Intervals | leetcode.com (Blind 75) | C | none |
| L2 | Counting Bits | leetcode.com (Blind 75) | C | none |
| L2 | Reverse Bits | leetcode.com (Blind 75) | C | none |
| L2 | Rotate Image | leetcode.com (Blind 75) | C | none |
| L2 | Spiral Matrix | leetcode.com (Blind 75) | C | none |
| L2 | Set Matrix Zeroes | leetcode.com (Blind 75) | C | none |
| L2 | Happy Number | neetcode.io | P (named in p3-02 only) | equivalent now solved: p3-02 A8 (Floyd on x → f(x)) |
| L2 | Min Stack | neetcode.io | C | none |
| L2 | Sum of Two Integers without + | leetcode.com (Blind 75) | C | none |
| L3 | LRU Cache: the subtle points | leetcode.com (Blind 75) | C | none |
| L3 | LFU Cache in O(1) | geeksforgeeks.org | C | none |
| L3 | Insert Delete GetRandom O(1) | geeksforgeeks.org | C | none |
| L3 | Minimum Interval to Include Each Query | neetcode.io | C | none |
| L3 | Multiply Strings | neetcode.io | M | added §14.4 C6 |
| L3 | Detect Squares | neetcode.io | M | added §14.6 E9 |
| L3 | Design Twitter (feed via k-way merge) | neetcode.io | M | added §14.6 E8 |
| L3 | Bloom filter: how it works and how to size it | algomaster.io | C | none |
| L3 | HyperLogLog in 12 KB; merging sketches | algomaster.io | C | none |
| L3 | Reservoir sampling with a uniformity proof | geeksforgeeks.org | C | none |
| L3 | K-th largest: compare heap, sort, quickselect | techinterview.org | C | none |
| L3 | Using constraints to infer target complexity | techinterview.org | C | none |
| L4 | Rate limiting a public API across 30 instances | designgurus.io | C | none |
| L4 | A shared LRU becomes a bottleneck under 200 threads | designgurus.io | C | none |
| L4 | Top-k search queries in the last hour | interviewing.io | C | none |
| L5 | How AI coding assistants change prep and interviews | lethain.com | C | none |
| L5 | History of the algorithmic interview format | staffeng.com | C | none |
| L5 | Staff-level coding signal: trade-offs and extensibility, not just correctness | designgurus.io | C | none |

**Coverage:** before 30/34 (88%) → after 34/34 (100%).
**Remaining gaps:** none in scope. Consistent hashing was asked alongside these but belongs to the distributed-systems / system-design part of the book. Reverse Integer and Plus One are not solved; they are trivial overflow and carry drills.

---

## Totals

- **Questions checked:** 281 across the eight chapters.
- **Coverage before → after:** 254/281 (90%) → 281/281 (100%), with Partial counted as not covered.
- **Edits made:** 25 additions.
  - 21 new exercises, each with a full Java 21 solution that was compiled and tested.
  - 2 new fundamentals subsections: p3-01 §3.16 on complexity classes, and p3-05 §3.11 on SCCs, bridges, Euler paths and flows.
  - 2 new §15 interview Q&As: the NP-hard scheduling scenario in p3-01, and SCCs with Kosaraju code in p3-05.

| Chapter | Additions | New exercises |
|---|---|---|
| p3-01 | 6 | A8, A9, A10, C7 (plus §3.16 and one Q&A) |
| p3-02 | 2 | A8, C8 |
| p3-03 | 1 | C7 |
| p3-04 | 6 | A9, A10, A11, A12, D7, D8 |
| p3-05 | 4 | A8, C8 (plus §3.11 and one Q&A) |
| p3-06 | 2 | E8, E9 |
| p3-07 | 1 | D8 |
| p3-08 | 3 | C6, E8, E9 |
