# Advanced Software Engineering Project Portfolio

## Research backlog, overall ranking, domain rankings, and implementation references

**Prepared:** December 2026\
**Purpose:** Select one or two technically substantial projects that
demonstrate engineering depth beyond ordinary CRUD applications.

------------------------------------------------------------------------

## How to use this document

This document consolidates the 35 project ideas into three shortlists:

-   **Shortlist 1 (Projects 1--10):** Strong engineering projects.
-   **Shortlist 2 (Projects 11--20):** Advanced infrastructure projects.
-   **Shortlist 3 (Projects 21--35):** Deep computer science and
    infrastructure projects, with individual research references.

The rankings are qualitative engineering judgments, not measured
recruiter preferences or guarantees of employment. The project
references are starting points for studying architecture, code,
documentation, issues and contribution guidelines. They are not
endorsements to copy an existing product.

### Scoring model for the overall ranking

Each project receives a score out of 10 across five dimensions:

  ------------------------------------------------------------------------
  Criterion                                   Weight What it measures
  --------------------- ---------------------------- ---------------------
  Engineering depth                              30% Difficulty of the
                                                     underlying
                                                     algorithms, systems
                                                     concepts and
                                                     correctness
                                                     requirements

  Learning density                               25% Number and depth of
                                                     technical disciplines
                                                     learned

  Interview                                      20% Ability to explain
  defensibility                                      trade-offs,
                                                     internals, failure
                                                     modes and measurable
                                                     results

  Open-source learning                           15% Availability of
  path                                               credible
                                                     implementations,
                                                     specifications and
                                                     technical
                                                     documentation

  Solo-build                                     10% Whether a meaningful,
  feasibility                                        demonstrable version
                                                     can be built
                                                     independently
  ------------------------------------------------------------------------

**Important:** A high score does not mean the project is easy. A
hypervisor scores highly for depth but has a much steeper learning curve
than a workflow engine. Solo-build feasibility measures whether a scoped
version is realistic, not whether a production-grade clone is.

------------------------------------------------------------------------

# Part 1 --- Overall ranking of all 35 projects

The overall order balances technical depth, learning value, portfolio
defensibility and the ability to finish a credible implementation.

  -------------------------------------------------------------------------------------------
      Overall rank Project           Domain                 Score / 10 Why it ranks here
  ---------------- ----------------- ---------------- ---------------- ----------------------
                 1 Database Engine   Database                      9.7 Combines storage,
                   From Scratch      internals /                       indexing, query
                                     systems                           execution,
                                                                       transactions,
                                                                       concurrency and crash
                                                                       recovery.

                 2 Durable Workflow  Distributed                   9.6 Excellent mix of state
                   Execution Engine  systems /                         machines, persistence,
                                     orchestration                     retries, replay,
                                                                       idempotency and
                                                                       failure recovery.

                 3 Distributed       Distributed                   9.5 Deep work on event
                   Stream Processing computing / data                  time, state,
                   Engine            systems                           checkpoints,
                                                                       parallelism,
                                                                       backpressure and
                                                                       recovery.

                 4 Columnar Database Database /                    9.4 Connects storage
                   & Vectorized      performance                       layout, query
                   Query Engine      engineering                       planning, CPU cache
                                                                       locality, SIMD and
                                                                       analytical execution.

                 5 Mini Kafka /      Distributed                   9.3 Demonstrates logs,
                   Event Streaming   systems /                         partitioning,
                   Platform          messaging                         replication, ordering,
                                                                       consumer offsets and
                                                                       delivery semantics.

                 6 Hypervisor /      Computer                      9.2 Deep low-level work
                   Virtual Machine   architecture /                    across CPU execution,
                   Monitor           virtualization                    memory, isolation and
                                                                       device emulation.

                 7 Mini Docker /     Operating                     9.1 Practical Linux
                   Container Runtime systems /                         internals, namespaces,
                                     virtualization                    cgroups, filesystem
                                                                       isolation and process
                                                                       lifecycle.

                 8 Distributed Job   Distributed                   9.0 Strong practical
                   Scheduling        backend /                         demonstration of
                   Platform          infrastructure                    queues, leases,
                                                                       retries, worker
                                                                       failure and
                                                                       scheduling.

                 9 Network Protocol  Networking /                  8.9 Requires protocol
                   Analyzer & TCP/IP systems                           knowledge, packet
                   Stack             programming                       parsing, connection
                                                                       state, retransmission
                                                                       and reassembly.

                10 eBPF-Based        Linux kernel /                8.9 Shows kernel-level
                   Production        observability                     observability, event
                   Performance                                         collection and
                   Profiler                                            performance analysis.

                11 Peer-to-Peer File P2P networking /              8.8 Combines content
                   Synchronization   storage                           hashing, peer
                   Network                                             discovery,
                                                                       synchronization,
                                                                       conflict handling and
                                                                       network resilience.

                12 Mini Google       Search /                      8.8 Crawler, indexing,
                   Search Engine     information                       ranking, deduplication
                                     retrieval                         and query performance
                                                                       provide strong
                                                                       algorithmic depth.

                13 Reproducible      Developer                     8.7 Dependency graphs,
                   Build System &    infrastructure /                  incremental work,
                   Dependency        compilers                         caching, determinism
                   Resolver                                            and parallel
                                                                       execution.

                14 API Gateway &     Networking /                  8.6 Routing, discovery,
                   Service Mesh      distributed                       security, retries,
                                     infrastructure                    circuit breakers and
                                                                       traffic management.

                15 Observability     Infrastructure /              8.6 Real production
                   Platform (Mini    telemetry                         concerns: metrics,
                   Datadog)                                            logs, traces,
                                                                       ingestion, cardinality
                                                                       and alerting.

                16 Time-Series       Database / data               8.5 High-ingest storage,
                   Database          infrastructure                    time-range queries,
                                                                       compression, retention
                                                                       and compaction.

                17 CDN & Global      Networking /                  8.5 Cache consistency,
                   Caching Network   distributed                       eviction, routing,
                                     caching                           invalidation and
                                                                       origin resilience.

                18 Zero-Trust        Security /                    8.4 Policy evaluation,
                   Identity &        identity                          identity propagation,
                   Authorization     infrastructure                    access models,
                   Engine                                              revocation and
                                                                       distributed decisions.

                19 Secrets           Cryptography /                8.4 Key lifecycle,
                   Management & Key  security                          envelope encryption,
                   Rotation Service  infrastructure                    secret delivery,
                                                                       auditability and
                                                                       rotation safety.

                20 Programming       Compilers /                   8.4 Lexer, parser, AST,
                   Language &        programming                       type checking, IR,
                   Compiler          languages                         optimization and
                                                                       runtime execution.

                21 Package Manager & Developer tools               8.3 Dependency resolution,
                   Supply-Chain      / software                        signatures, artifact
                   Verification      security                          integrity, lockfiles
                   System                                              and reproducible
                                                                       installation.

                22 Edge Computing    Distributed                   8.3 Portable sandboxed
                   Platform with     runtime / edge                    execution, placement,
                   WebAssembly       computing                         scheduling, caching
                                                                       and failure handling.

                23 Collaborative     Distributed                   8.2 CRDT or OT design,
                   Document Editor   algorithms /                      causal ordering,
                                     real-time                         offline edits and
                                     systems                           convergent state.

                24 Geospatial        Computational                 8.2 Spatial indexing,
                   Database Engine   geometry /                        geometric predicates,
                                     databases                         joins and coordinate
                                                                       systems.

                25 Personal Cloud    Distributed                   8.1 Chunking, resumable
                   Storage System    storage                           uploads, replication,
                                                                       deduplication and
                                                                       recovery.

                26 Git-Like Version  Developer tools               8.0 Content-addressable
                   Control System    / systems                         storage, commit
                                     programming                       graphs, diffs and
                                                                       three-way merging.

                27 Feature Flag &    Product                       7.9 Deterministic
                   Experimentation   infrastructure /                  bucketing, low-latency
                   Platform          statistics                        evaluation, rollout
                                                                       and experiment
                                                                       analysis.

                28 GPU Compute       Parallel                      7.9 Resource allocation,
                   Scheduler         computing /                       GPU memory
                                     resource                          constraints, fairness
                                     management                        and workload
                                                                       scheduling.

                29 Federated         ML / distributed              7.8 Local training,
                   Learning Platform computing /                       aggregation, client
                                     privacy                           dropout, non-IID data
                                                                       and privacy
                                                                       trade-offs.

                30 Real-Time         Networking /                  7.8 Server-authoritative
                   Multiplayer Game  concurrency                       state,
                   Server                                              synchronization,
                                                                       latency and concurrent
                                                                       updates.

                31 Digital Forensics Cybersecurity /               7.7 Process isolation,
                   & Malware         analysis                          telemetry, static and
                   Behaviour Sandbox                                   dynamic analysis, and
                                                                       safe reporting.

                32 Smart Traffic     Algorithms /                  7.6 Scheduling, graph
                   Intersection      optimization                      modelling, queueing,
                   Simulator                                           dynamic routing and
                                                                       multi-objective
                                                                       optimization.

                33 Disaster Response Geospatial /                  7.6 Dynamic routing,
                   & Resource        operations                        constrained resource
                   Optimization      research                          allocation, capacity
                   Engine                                              and changing road
                                                                       conditions.

                34 Operating System  Operating                     7.5 Excellent
                   & Process         systems /                         fundamentals, but a
                   Scheduler         education                         simulator is less
                   Simulator                                           demanding than
                                                                       implementing a real
                                                                       runtime.

                35 Distributed       Distributed                   7.4 Very useful for
                   Internet Failure  systems /                         learning, but value
                   Simulator         simulation                        depends on
                                                                       implementing realistic
                                                                       protocols and
                                                                       experiments rather
                                                                       than only visualizing
                                                                       failures.
  -------------------------------------------------------------------------------------------

### How to interpret the ranking

-   **Best balance of depth and finishability:** Database Engine,
    Durable Workflow Engine, Distributed Job Scheduler.
-   **Most demanding low-level work:** Hypervisor, Container Runtime,
    eBPF Profiler, TCP/IP Stack.
-   **Best data infrastructure portfolio:** Stream Processor, Columnar
    Database, Time-Series Database, Search Engine.
-   **Best security/infrastructure portfolio:** Zero-Trust
    Authorization, Secrets Manager, Supply-Chain Verification.
-   **Best unusual problem domain:** GPU Scheduler, Federated Learning,
    Geospatial Database, Disaster Response Engine.

A project can move up or down substantially depending on scope. A real,
tested mini database with recovery and benchmarks is more valuable than
a large-looking database UI that delegates all work to SQLite.

------------------------------------------------------------------------

# Part 2 --- Rankings from different perspectives

These are separate rankings for different goals. They should not be
confused with the overall ranking.

## 2.1 Best for deep computer science knowledge

1.  Hypervisor / Virtual Machine Monitor
2.  Programming Language & Compiler
3.  Database Engine From Scratch
4.  Network Protocol Analyzer & TCP/IP Stack
5.  Columnar Database & Vectorized Query Engine
6.  Container Runtime
7.  eBPF Performance Profiler
8.  Operating System & Process Scheduler Simulator

**Why:** These projects force you to reason about execution, memory, CPU
behavior, storage, protocols and formal correctness.

## 2.2 Best for backend engineering interviews

1.  Durable Workflow Execution Engine
2.  Distributed Job Scheduling Platform
3.  Mini Kafka / Event Streaming Platform
4.  Database Engine From Scratch
5.  API Gateway & Service Mesh
6.  Observability Platform
7.  Personal Cloud Storage System
8.  Time-Series Database

**Why:** These let you discuss API design, state, persistence,
concurrency, retries, consistency, scaling and failure recovery.

## 2.3 Best for infrastructure / platform engineering

1.  Container Runtime
2.  Observability Platform
3.  CDN & Global Caching Network
4.  Reproducible Build System
5.  Edge Computing Platform with WebAssembly
6.  API Gateway & Service Mesh
7.  eBPF Performance Profiler
8.  Secrets Management Service

**Why:** These resemble tools used by platform, SRE, cloud and
developer-infrastructure teams.

## 2.4 Best for unusual, memorable portfolio projects

1.  GPU Compute Scheduler
2.  Disaster Response & Resource Optimization Engine
3.  Federated Learning Platform
4.  Hypervisor
5.  eBPF Performance Profiler
6.  Geospatial Database
7.  Edge Computing Platform
8.  Digital Forensics Sandbox

**Why:** They are less common than standard web applications. Their
value comes from rigorous implementation and evidence, not novelty
alone.

## 2.5 Best for learning multiple disciplines together

1.  Distributed Stream Processing Engine
2.  Columnar Database & Vectorized Query Engine
3.  Peer-to-Peer File Synchronization Network
4.  Durable Workflow Execution Engine
5.  Edge Computing Platform with WebAssembly
6.  Container Runtime
7.  Network Protocol Analyzer & TCP/IP Stack
8.  Observability Platform

**Why:** Each combines several areas that are often taught separately.

------------------------------------------------------------------------

# Part 3 --- Detailed research guide for the 15 newest projects

The following 15 projects are the most recent shortlist. Each section
explains the problem, what to build, the technical challenges, a
sensible implementation sequence, what to measure, and public projects
or documentation to study.

## Project 21 --- Hypervisor / Virtual Machine Monitor

**Domain:** Computer architecture, operating systems, virtualization,
low-level systems programming\
**Difficulty:** Extreme\
**Primary languages:** C, C++, Rust\
**Suggested scope:** Start with a small virtual machine monitor or
emulator before attempting hardware-assisted virtualization.

### Problem it solves

A hypervisor allows multiple guest operating systems or isolated guest
environments to share one physical machine. It mediates access to CPU,
memory and devices.

A realistic learning project is to build a small monitor that can create
a guest execution environment, allocate guest memory, execute or emulate
a limited instruction set, and expose virtual devices.

### Major components

1.  **Virtual CPU:** Represent guest registers, instruction pointer and
    execution state.
2.  **Memory virtualization:** Map guest-visible memory to host memory
    and enforce boundaries.
3.  **Guest execution:** Execute a small instruction set or use hardware
    virtualization support.
4.  **Virtual devices:** Provide a basic serial console, disk or network
    interface.
5.  **Lifecycle management:** Start, pause, stop, snapshot and restore
    guest state.
6.  **Isolation:** Prevent guest operations from accessing host
    resources outside the permitted boundary.

### Difficult engineering problems

-   Privilege levels and CPU virtualization extensions.
-   Guest-to-host memory translation.
-   Interrupts and device emulation.
-   VM exits and transitions between guest and host.
-   Resource isolation and cleanup.
-   Snapshot consistency.

### Build sequence

-   Phase 1: Write a CPU emulator for a tiny instruction set.
-   Phase 2: Add registers, memory and a loader.
-   Phase 3: Add a console device and guest program execution.
-   Phase 4: Explore KVM or another hardware virtualization interface.
-   Phase 5: Add VM lifecycle controls and snapshots.
-   Phase 6: Benchmark execution overhead against native execution.

### Evidence to publish

-   Guest instruction throughput.
-   Memory overhead per VM.
-   Startup and shutdown latency.
-   Isolation tests.
-   A trace explaining guest/host transitions.

### Research sources

-   [QEMU source repository](https://github.com/qemu/qemu) --- machine
    emulation and virtualization architecture.
-   [KVM
    documentation](https://www.kernel.org/doc/html/latest/virt/kvm/index.html)
    --- Linux kernel virtualization interface.
-   [Firecracker](https://github.com/firecracker-microvm/firecracker)
    --- microVM design and lightweight virtual machines.
-   [Build Your Own X: emulator / virtual
    machine](https://github.com/codecrafters-io/build-your-own-x) ---
    learning paths and implementation tutorials.

**Important scope warning:** A production hypervisor is a very large
undertaking. A small emulator or KVM-based monitor with a clearly
defined feature set is a credible solo project. Do not claim to have
built a full hypervisor if you have only wrapped an existing VM process.

------------------------------------------------------------------------

## Project 22 --- eBPF-Based Production Performance Profiler

**Domain:** Linux kernel, observability, performance engineering,
networking\
**Difficulty:** Extreme\
**Primary languages:** C, Rust, Go\
**Suggested scope:** A Linux-only command-line profiler with a small
dashboard.

### Problem it solves

Application developers often see that a service is slow but cannot
easily identify whether the delay comes from CPU scheduling, disk I/O,
network activity, locks or system calls.

eBPF allows controlled programs to observe selected kernel events
without requiring a custom kernel build for every instrumentation task.

### Major components

1.  **Kernel probes:** Attach to selected tracepoints, kprobes or other
    supported hooks.
2.  **Event transport:** Send kernel observations to user space using
    suitable BPF maps or ring buffers.
3.  **Process attribution:** Associate events with process IDs, command
    names and cgroups.
4.  **Aggregation:** Calculate rates, distributions and latency
    histograms.
5.  **Visualization:** Show CPU, file I/O, network and syscall activity.
6.  **Export:** Provide structured output and metrics for other
    monitoring systems.

### Difficult engineering problems

-   Kernel/user-space data exchange.
-   Event loss and buffer sizing.
-   Sampling overhead.
-   Kernel version and feature compatibility.
-   Process lifecycle tracking.
-   Symbol resolution and stack traces.
-   Safe permissions and verifier constraints.

### Build sequence

-   Phase 1: Build a user-space process monitor.
-   Phase 2: Add a single eBPF tracepoint and collect events.
-   Phase 3: Attribute events to processes and cgroups.
-   Phase 4: Add latency histograms and filtering.
-   Phase 5: Add flame graphs or a simple timeline.
-   Phase 6: Measure profiler overhead under load.

### Evidence to publish

-   CPU and I/O bottleneck detection examples.
-   Event loss rate.
-   Profiler overhead as a percentage.
-   Kernel versions tested.
-   Before/after latency distributions.

### Research sources

-   [BCC repository](https://github.com/iovisor/bcc) --- BPF-based Linux
    I/O, networking and monitoring tools.
-   [Inspektor
    Gadget](https://github.com/inspektor-gadget/inspektor-gadget) ---
    eBPF-based system inspection, including Kubernetes-aware collection.
-   [eBPF Foundation project
    directory](https://ebpf.foundation/projects/) --- ecosystem and
    project landscape.
-   [Linux BPF documentation](https://docs.kernel.org/bpf/) --- kernel
    documentation and concepts.

------------------------------------------------------------------------

## Project 23 --- Peer-to-Peer File Synchronization Network

**Domain:** P2P networking, distributed storage, cryptographic hashing,
synchronization\
**Difficulty:** Very high\
**Primary languages:** Go, Rust\
**Suggested scope:** Synchronize folders between three or more machines,
including offline and reconnecting peers.

### Problem it solves

A centralized cloud storage service is not always desirable. A
peer-to-peer system lets devices exchange file changes directly while
preserving integrity and handling intermittent connectivity.

### Major components

1.  **Peer identity:** Give each device a stable cryptographic identity.
2.  **Discovery:** Find peers on a local network or through a discovery
    service.
3.  **File scanner:** Detect file creation, modification, rename and
    deletion.
4.  **Block/chunk engine:** Divide files into blocks and calculate
    cryptographic hashes.
5.  **Transfer protocol:** Request only missing blocks from available
    peers.
6.  **Version tracking:** Track file versions and device state.
7.  **Conflict handling:** Detect concurrent edits and avoid silent data
    loss.
8.  **Security:** Authenticate peers and encrypt network communication.

### Difficult engineering problems

-   NAT traversal and peer reachability.
-   Simultaneous modifications.
-   Partial transfer recovery.
-   File rename and deletion semantics.
-   Hash verification and corrupted blocks.
-   Peer disconnection and rejoining.
-   Efficient scanning of large directories.

### Build sequence

-   Phase 1: Synchronize one folder between two local processes.
-   Phase 2: Introduce content hashes and block transfer.
-   Phase 3: Add multiple peers and peer discovery.
-   Phase 4: Add offline edits and conflict detection.
-   Phase 5: Add encryption and authentication.
-   Phase 6: Test large folders, disconnections and corrupted transfers.

### Evidence to publish

-   Bytes transferred after a small file change.
-   Synchronization convergence time.
-   Recovery after peer disconnection.
-   Integrity verification success rate.
-   Performance across different file sizes.

### Research sources

-   [Syncthing repository](https://github.com/syncthing/syncthing) ---
    peer-to-peer continuous file synchronization.
-   [Syncthing synchronization
    design](https://github.com/syncthing/docs/blob/main/users/syncing.rst)
    --- block-based transfer and file synchronization concepts.
-   [IPFS Kubo](https://github.com/ipfs/kubo) --- content-addressed
    peer-to-peer data infrastructure.
-   [Build Your Own X: BitTorrent
    client](https://github.com/codecrafters-io/build-your-own-x) --- P2P
    implementation learning path.

------------------------------------------------------------------------

## Project 24 --- Time-Series Database

**Domain:** Database internals, storage engines, data infrastructure,
analytics\
**Difficulty:** Very high\
**Primary languages:** Go, Rust, C++\
**Suggested scope:** Build a single-node time-series database with
durable writes, indexed range queries and retention.

### Problem it solves

Metrics, sensors, telemetry and financial market feeds produce
timestamped records continuously. A conventional row-oriented design may
not be optimal for high-ingest workloads and time-range analytics.

### Major components

1.  **Write-ahead log:** Persist incoming writes before acknowledging
    them.
2.  **In-memory write buffer:** Accumulate recent data for efficient
    writes.
3.  **Immutable storage files:** Flush sorted data to disk.
4.  **Time partitioning:** Organize data by time ranges.
5.  **Indexing:** Locate series and relevant time ranges quickly.
6.  **Compression:** Reduce timestamp and value storage costs.
7.  **Compaction:** Merge files and remove obsolete versions.
8.  **Retention:** Delete or downsample old data according to policy.

### Difficult engineering problems

-   Out-of-order writes.
-   Crash recovery.
-   Compaction and write amplification.
-   Index size and lookup performance.
-   Compression/decompression overhead.
-   Concurrent reads and writes.
-   Retention without blocking active queries.

### Build sequence

-   Phase 1: Implement append-only durable writes.
-   Phase 2: Add an in-memory buffer and sorted disk segments.
-   Phase 3: Add series indexing and range queries.
-   Phase 4: Add compression and compaction.
-   Phase 5: Add retention and crash recovery.
-   Phase 6: Benchmark ingest and query workloads.

### Evidence to publish

-   Sustained writes per second.
-   Range-query p50/p95/p99 latency.
-   Disk bytes per point.
-   Compression ratio.
-   Recovery time after forced termination.

### Research sources

-   [InfluxDB repository](https://github.com/influxdata/influxdb) ---
    open-source time-series and event database.
-   [Prometheus repository](https://github.com/prometheus/prometheus)
    --- metrics collection and time-series storage concepts.
-   [RocksDB repository](https://github.com/facebook/rocksdb) ---
    LSM-based storage engine concepts.
-   [LSM-tree paper](https://www.cs.umb.edu/~poneil/lsmtree.pdf) ---
    foundational storage design reference.

------------------------------------------------------------------------

## Project 25 --- GPU Compute Scheduler

**Domain:** Parallel computing, operating systems, resource scheduling,
ML infrastructure\
**Difficulty:** Very high to research-level\
**Primary languages:** Python, Go, C++\
**Suggested scope:** Simulate GPU devices and schedule workloads first;
integrate real GPU telemetry only if hardware is available.

### Problem it solves

Multiple teams may submit GPU workloads with different memory needs,
priorities, durations and deadlines. A scheduler must allocate scarce
GPU resources while balancing fairness, throughput and utilization.

### Major components

1.  **Workload API:** Accept jobs with GPU count, memory, duration and
    priority.
2.  **Resource inventory:** Track GPU capacity and availability.
3.  **Admission control:** Decide whether a workload can start.
4.  **Queueing:** Maintain pending workloads.
5.  **Placement:** Select suitable GPU devices or nodes.
6.  **Fair sharing:** Allocate resources across users or teams.
7.  **Preemption:** Reclaim resources when policy permits.
8.  **Telemetry:** Track utilization, wait time and job outcomes.

### Difficult engineering problems

-   Fragmented GPU memory.
-   Fairness versus utilization.
-   Starvation and priority inversion.
-   Gang scheduling for multi-GPU jobs.
-   Workload placement and topology.
-   Preemption cost.
-   Scheduling under uncertain job duration.

### Build sequence

-   Phase 1: Create a simulator with synthetic GPU inventory.
-   Phase 2: Implement FIFO, priority and fair-share policies.
-   Phase 3: Add GPU memory and multi-GPU placement.
-   Phase 4: Add preemption and admission checks.
-   Phase 5: Add workload traces and compare policies.
-   Phase 6: Integrate Kubernetes or a real GPU if available.

### Evidence to publish

-   GPU utilization.
-   Average and p95 queue wait.
-   Job completion time.
-   Fairness across tenants.
-   Rejected or preempted workloads.
-   Comparison of scheduling policies on the same workload trace.

### Research sources

-   [Kueue](https://github.com/kubernetes-sigs/kueue) ---
    Kubernetes-native job queueing and scheduling, including quotas,
    fair sharing, preemption and device quotas.
-   [Kueue documentation](https://kueue.sigs.k8s.io/docs/) --- concepts
    and implementation guidance.
-   [Volcano](https://github.com/volcano-sh/volcano) --- batch
    scheduling and high-performance computing workloads on Kubernetes.
-   [vLLM](https://github.com/vllm-project/vllm) --- high-throughput LLM
    serving and GPU resource utilization.

------------------------------------------------------------------------

## Project 26 --- Columnar Database & Vectorized Query Engine

**Domain:** Database internals, analytical processing, compilers, CPU
performance\
**Difficulty:** Extreme\
**Primary languages:** C++, Rust, Java\
**Suggested scope:** Build a local analytical engine for CSV or
Parquet-like datasets.

### Problem it solves

Analytical workloads often scan a small number of columns across
millions of rows. Columnar storage improves locality for these
operations and can enable vectorized execution.

### Major components

1.  **Columnar storage:** Store values by column rather than complete
    row.
2.  **Data types and null representation:** Define physical layouts for
    values.
3.  **Encoding:** Implement dictionary encoding and run-length encoding.
4.  **Query parser:** Support a small SQL subset.
5.  **Query planner:** Convert queries into an execution plan.
6.  **Vectorized operators:** Process batches rather than one row at a
    time.
7.  **Predicate pushdown:** Filter early to reduce data scanned.
8.  **Parallel execution:** Execute independent scans or partitions
    concurrently.

### Difficult engineering problems

-   Memory layout and alignment.
-   SIMD and cache locality.
-   Encoding trade-offs.
-   Null semantics.
-   Query plan optimization.
-   Memory pressure and spill-to-disk.
-   Parallel aggregation and synchronization.

### Build sequence

-   Phase 1: Load typed columns from CSV.
-   Phase 2: Implement filtering and aggregation.
-   Phase 3: Add a small SQL parser and planner.
-   Phase 4: Add vectorized batch execution.
-   Phase 5: Add encodings and predicate pushdown.
-   Phase 6: Benchmark against row-oriented execution and SQLite/DuckDB
    for selected workloads.

### Evidence to publish

-   Scan throughput.
-   Query latency by operation.
-   Memory consumption.
-   Compression ratio.
-   Speedup from vectorization.
-   Performance across selective and non-selective queries.

### Research sources

-   [DuckDB repository](https://github.com/duckdb/duckdb) --- analytical
    database implementation.
-   [Apache Arrow repository](https://github.com/apache/arrow) ---
    columnar in-memory format and cross-language data interchange.
-   [Arrow columnar format
    specification](https://arrow.apache.org/docs/format/Columnar.html)
    --- physical layouts, buffers and data types.
-   [Apache DataFusion](https://github.com/apache/datafusion) ---
    extensible query execution framework.
-   [MonetDB/X100 paper](https://www.cidrdb.org/cidr2005/papers/P19.pdf)
    --- influential work on vectorized query processing.

------------------------------------------------------------------------

## Project 27 --- Durable Workflow Execution Engine

**Domain:** Distributed systems, state machines, orchestration,
persistence\
**Difficulty:** Very high\
**Primary languages:** Go, Java, TypeScript\
**Suggested scope:** A workflow engine that survives process and worker
restarts.

### Problem it solves

A long-running workflow may involve external APIs, timers, human
approvals and multiple workers. A normal in-memory job queue loses
execution progress when a process crashes.

A durable workflow engine records progress so that work can resume
safely.

### Major components

1.  **Workflow definition:** Define steps, dependencies, timers and
    branches.
2.  **Execution state machine:** Track the state of every workflow.
3.  **Event history:** Persist scheduled tasks, results, signals and
    transitions.
4.  **Task queue:** Dispatch activities to workers.
5.  **Worker leases:** Detect abandoned work.
6.  **Retry engine:** Apply retry policies and timeouts.
7.  **Idempotency:** Prevent repeated external effects.
8.  **Compensation:** Support Saga-style corrective actions.
9.  **Replay:** Reconstruct workflow state from event history.

### Difficult engineering problems

-   Crash recovery.
-   Deterministic replay.
-   Duplicate task execution.
-   External side effects.
-   Worker leases and heartbeats.
-   Workflow version changes.
-   Timer durability.
-   Exactly-once effect versus at-least-once execution.

### Build sequence

-   Phase 1: Execute a workflow in one process.
-   Phase 2: Persist workflow state and event history.
-   Phase 3: Add independent workers and task queues.
-   Phase 4: Add leases, heartbeats and retry policies.
-   Phase 5: Add replay, idempotency and compensation.
-   Phase 6: Kill workers and the coordinator at controlled points and
    verify recovery.

### Evidence to publish

-   Workflow completion rate under injected failures.
-   Duplicate side-effect count.
-   Recovery time.
-   Queue throughput.
-   Workflow history size.
-   Replay correctness tests.

### Research sources

-   [Temporal repository](https://github.com/temporalio/temporal) ---
    durable execution service implementation.
-   [Temporal durable execution
    documentation](https://docs.temporal.io/durable-execution) --- event
    history, retries, resumption and compensation.
-   [Netflix Conductor](https://github.com/Netflix/conductor) ---
    workflow orchestration reference.
-   [AWS Saga
    pattern](https://docs.aws.amazon.com/prescriptive-guidance/latest/cloud-design-patterns/saga.html)
    --- distributed transaction compensation concepts.

------------------------------------------------------------------------

## Project 28 --- Distributed Stream Processing Engine

**Domain:** Distributed computing, data engineering, event processing\
**Difficulty:** Extreme\
**Primary languages:** Java, Scala, Go\
**Suggested scope:** Build a multi-worker engine for event ingestion,
windowed aggregation and checkpoint recovery.

### Problem it solves

Batch systems wait for a dataset to accumulate. Stream processors
continuously process events and produce results with low latency.

Examples include fraud signals, sensor monitoring, clickstream analytics
and operational alerts.

### Major components

1.  **Sources:** Read events from a queue or generated stream.
2.  **Operator graph:** Represent filters, maps, joins and aggregations.
3.  **Partitioning:** Distribute records across workers.
4.  **Event time:** Use event timestamps rather than only machine
    clocks.
5.  **Watermarks:** Track progress while allowing late-arriving events.
6.  **Stateful operators:** Maintain window and keyed state.
7.  **Checkpointing:** Persist consistent operator state.
8.  **Backpressure:** Slow upstream work when downstream capacity is
    insufficient.

### Difficult engineering problems

-   Out-of-order and late events.
-   State partitioning and redistribution.
-   Checkpoint consistency.
-   Recovery from worker failure.
-   Exactly-once processing semantics.
-   Skewed keys.
-   Backpressure and memory limits.

### Build sequence

-   Phase 1: Single-process stream operators.
-   Phase 2: Event-time windows and watermarks.
-   Phase 3: Partitioned multi-worker execution.
-   Phase 4: Stateful operators and checkpointing.
-   Phase 5: Recovery and replay.
-   Phase 6: Load tests with late events and worker failures.

### Evidence to publish

-   Events processed per second.
-   End-to-end p50/p95/p99 latency.
-   Recovery time.
-   Checkpoint duration and size.
-   Late-event handling correctness.
-   Backpressure behavior.

### Research sources

-   [Apache Flink repository](https://github.com/apache/flink) ---
    distributed stream-processing engine.
-   [Flink event time and
    watermarks](https://github.com/apache/flink/blob/master/docs/content/docs/concepts/time.md)
    --- event-time semantics and late data.
-   [Apache Beam programming
    guide](https://beam.apache.org/documentation/programming-guide/) ---
    unified batch and streaming model.
-   [Dataflow Model
    paper](https://www.vldb.org/pvldb/vol8/p1792-Akidau.pdf) ---
    foundational stream-processing model.

------------------------------------------------------------------------

## Project 29 --- Geospatial Database Engine

**Domain:** Computational geometry, databases, GIS, spatial indexing\
**Difficulty:** Very high\
**Primary languages:** C++, Rust, Java\
**Suggested scope:** Build a spatial index and query engine for points,
rectangles and polygons.

### Problem it solves

Ordinary database indexes are not always suitable for queries involving
geometry and spatial relationships.

A geospatial engine answers questions such as: - Which locations are
within a radius? - Which roads intersect a region? - Which points lie
inside a polygon? - Which objects are nearest to a given coordinate?

### Major components

1.  **Geometry model:** Points, lines, polygons and bounding boxes.
2.  **Spatial index:** R-tree or another spatial structure.
3.  **Candidate filtering:** Use bounding boxes to narrow possible
    matches.
4.  **Exact predicates:** Calculate intersection, containment and
    distance.
5.  **Coordinate handling:** Define coordinate reference systems and
    transformations.
6.  **Query interface:** Support spatial filters, joins and
    nearest-neighbor searches.

### Difficult engineering problems

-   Index insertion and splitting.
-   False positives from bounding-box filtering.
-   Geometric precision and edge cases.
-   Coordinate system differences.
-   Spatial join performance.
-   Nearest-neighbor query correctness.

### Build sequence

-   Phase 1: Implement geometry types and predicates.
-   Phase 2: Build an R-tree.
-   Phase 3: Add indexed range and radius queries.
-   Phase 4: Add polygon intersection and containment.
-   Phase 5: Add spatial joins and nearest-neighbor search.
-   Phase 6: Benchmark against a brute-force baseline.

### Evidence to publish

-   Query latency with and without indexing.
-   Index size.
-   Insert/update performance.
-   Accuracy tests for geometric edge cases.
-   Spatial join throughput.

### Research sources

-   [PostGIS repository](https://github.com/postgis/postgis) --- spatial
    database extension for PostgreSQL.
-   [PostGIS documentation](https://postgis.net/documentation/) ---
    spatial types, indexes and query functions.
-   [libspatialindex](https://github.com/libspatialindex/libspatialindex)
    --- spatial indexing library.
-   [R-tree
    paper](https://www-db.deis.unibo.it/courses/SI-LS/papers/Gut84.pdf)
    --- foundational spatial index paper.

------------------------------------------------------------------------

## Project 30 --- Reproducible Build System & Dependency Resolver

**Domain:** Developer infrastructure, graph algorithms, compilers,
software supply chain\
**Difficulty:** Very high\
**Primary languages:** Go, Rust, Java\
**Suggested scope:** Build a small project dependency engine that
performs incremental and deterministic builds.

### Problem it solves

Large software projects contain many dependencies. Rebuilding everything
after every change wastes time. Reusing cached artifacts is only safe
when the build inputs and environment are correctly identified.

### Major components

1.  **Build description:** Define targets, inputs and commands.
2.  **Dependency graph:** Represent target relationships.
3.  **Cycle detection:** Reject invalid dependency cycles.
4.  **Content hashing:** Identify build inputs.
5.  **Incremental execution:** Rebuild only affected targets.
6.  **Artifact cache:** Reuse valid outputs.
7.  **Parallel scheduler:** Execute independent targets concurrently.
8.  **Hermetic execution:** Control environment and external inputs.

### Difficult engineering problems

-   Cache key correctness.
-   Hidden dependencies.
-   Deterministic output.
-   Parallel scheduling.
-   Dependency invalidation.
-   Sandboxing and environment control.
-   Cache corruption and versioning.

### Build sequence

-   Phase 1: Parse a simple build manifest.
-   Phase 2: Construct and validate a DAG.
-   Phase 3: Execute targets in dependency order.
-   Phase 4: Add content-based caching.
-   Phase 5: Add parallel execution.
-   Phase 6: Add reproducibility checks and sandboxing.

### Evidence to publish

-   Build time on clean versus incremental builds.
-   Cache hit rate.
-   Parallel speedup.
-   Reproducibility rate.
-   Correct invalidation tests.

### Research sources

-   [Bazel repository](https://github.com/bazelbuild/bazel) --- build
    and test system.
-   [Bazel documentation](https://bazel.build/concepts/build-ref) ---
    build graph and action concepts.
-   [Nix repository](https://github.com/NixOS/nix) --- reproducible and
    declarative build environment concepts.
-   [Build Systems à la
    Carte](https://www.microsoft.com/en-us/research/uploads/prod/2018/03/build-systems.pdf)
    --- research paper comparing build-system designs.

------------------------------------------------------------------------

## Project 31 --- Zero-Trust Identity & Authorization Engine

**Domain:** Cybersecurity, identity, access control, distributed
systems\
**Difficulty:** Very high\
**Primary languages:** Go, Java, TypeScript\
**Suggested scope:** Build a policy decision service and enforcement
middleware for multiple sample services.

### Problem it solves

Traditional role-based access control can become insufficient when
permissions depend on relationships, resource attributes, user context
and changing policies.

A centralized authorization engine evaluates whether a subject can
perform an action on a resource under a policy.

### Major components

1.  **Identity layer:** Represent users, services and groups.
2.  **Policy language:** Define authorization rules.
3.  **Policy decision point:** Evaluate access requests.
4.  **Policy enforcement point:** Enforce decisions in applications.
5.  **Relationship model:** Represent ownership, membership and
    delegation.
6.  **Context:** Consider device, network, time or resource sensitivity.
7.  **Audit trail:** Record policy decisions.
8.  **Revocation:** Propagate policy changes and invalidate stale
    decisions.

### Difficult engineering problems

-   Policy conflicts and precedence.
-   Policy evaluation latency.
-   Stale authorization caches.
-   Identity propagation between services.
-   Privilege escalation.
-   Audit integrity.
-   Safe policy rollout and rollback.

### Build sequence

-   Phase 1: Implement role-based access control.
-   Phase 2: Add attribute-based policies.
-   Phase 3: Add resource relationships.
-   Phase 4: Add a policy language and evaluator.
-   Phase 5: Integrate enforcement middleware in multiple services.
-   Phase 6: Test revocation, policy changes and adversarial cases.

### Evidence to publish

-   Policy evaluation latency.
-   Revocation propagation time.
-   Policy test coverage.
-   Cache correctness.
-   Audit completeness.
-   Security test cases.

### Research sources

-   [Open Policy Agent](https://github.com/open-policy-agent/opa) ---
    general-purpose policy engine and Rego.
-   [OpenFGA](https://github.com/openfga) --- relationship-based and
    attribute-based authorization inspired by Zanzibar.
-   [Google Zanzibar
    paper](https://research.google/pubs/zanzibar-googles-consistent-global-authorization-system/)
    --- large-scale authorization architecture.
-   [NIST Zero Trust
    Architecture](https://csrc.nist.gov/pubs/sp/800/207/final) ---
    zero-trust concepts and terminology.

------------------------------------------------------------------------

## Project 32 --- Secrets Management & Key Rotation Service

**Domain:** Cryptography, application security, infrastructure\
**Difficulty:** Very high\
**Primary languages:** Go, Rust\
**Suggested scope:** Build a local secrets service with encrypted
storage, policy-controlled access and safe key rotation.

### Problem it solves

Applications need database passwords, API tokens, certificates and
encryption keys. Storing these in source code or ordinary configuration
files creates serious security risks.

A secrets manager provides controlled access, lifecycle management and
audit records.

### Major components

1.  **Authentication:** Identify clients requesting secrets.
2.  **Authorization:** Check which clients can access which secret
    paths.
3.  **Encryption:** Encrypt stored secret material.
4.  **Key hierarchy:** Use a root or master key to protect
    data-encryption keys.
5.  **Versioning:** Track secret versions.
6.  **Rotation:** Issue and transition to new credentials or keys.
7.  **Leases:** Give temporary credentials an expiry.
8.  **Audit:** Record access without logging secret values.

### Difficult engineering problems

-   Key lifecycle and recovery.
-   Envelope encryption.
-   Rotation during active requests.
-   Revocation and stale credentials.
-   Memory exposure.
-   Audit integrity.
-   Backup and disaster recovery.

### Build sequence

-   Phase 1: Encrypted secret storage.
-   Phase 2: Client authentication and access policies.
-   Phase 3: Secret versioning and audit events.
-   Phase 4: Rotation and lease expiry.
-   Phase 5: Dynamic credential generation for a test database.
-   Phase 6: Threat modelling and security testing.

### Evidence to publish

-   Rotation without application downtime.
-   Revocation propagation time.
-   Unauthorized access test results.
-   Audit completeness.
-   Recovery procedure tests.

### Research sources

-   [HashiCorp Vault](https://github.com/hashicorp/vault) --- secrets
    management, encryption services and privileged access.
-   [Vault documentation](https://developer.hashicorp.com/vault/docs)
    --- storage, policies, leases and key management.
-   [OpenBao](https://github.com/openbao/openbao) --- open-source
    secrets management system.
-   [OWASP Secrets Management Cheat
    Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Secrets_Management_Cheat_Sheet.html)
    --- practical security guidance.

**Security warning:** Do not use this learning project to store real
production credentials. A homemade secrets manager should not be treated
as production-secure without an independent security review.

------------------------------------------------------------------------

## Project 33 --- Package Manager & Software Supply-Chain Verification System

**Domain:** Developer tools, dependency resolution, cryptography,
software security\
**Difficulty:** Very high\
**Primary languages:** Go, Rust, Python\
**Suggested scope:** Build a small package registry and client that
resolves dependencies and verifies artifacts.

### Problem it solves

Modern applications depend on many third-party packages. A compromised
package, dependency confusion attack or tampered artifact can affect the
entire application.

A package manager must resolve versions, retrieve artifacts and verify
that the downloaded content is trusted.

### Major components

1.  **Package registry:** Store package metadata and artifacts.
2.  **Version resolver:** Resolve semantic version constraints.
3.  **Dependency graph:** Build a complete dependency tree.
4.  **Lockfile:** Record exact versions and integrity hashes.
5.  **Artifact verification:** Validate checksums and signatures.
6.  **Installation engine:** Download and install packages.
7.  **Metadata:** Track publishers, provenance and advisories.
8.  **Audit:** Report vulnerable or untrusted dependencies.

### Difficult engineering problems

-   Version conflicts and dependency cycles.
-   Registry trust.
-   Signature and key management.
-   Dependency confusion.
-   Reproducibility.
-   Malicious package detection.
-   Cache integrity and artifact immutability.

### Build sequence

-   Phase 1: Create a local package registry.
-   Phase 2: Implement semantic version resolution.
-   Phase 3: Generate dependency lockfiles.
-   Phase 4: Add artifact hashes and signature verification.
-   Phase 5: Add provenance metadata and vulnerability advisories.
-   Phase 6: Test tampered packages and dependency-confusion scenarios.

### Evidence to publish

-   Resolution correctness.
-   Installation reproducibility.
-   Signature rejection tests.
-   Cache hit rate.
-   Dependency graph size and resolution time.

### Research sources

-   [uv repository](https://github.com/astral-sh/uv) --- Python package
    and project management implementation.
-   [Sigstore Cosign](https://github.com/sigstore/cosign) --- artifact
    signing and verification.
-   [Sigstore documentation](https://docs.sigstore.dev/) --- software
    artifact signing and transparency.
-   [The Update Framework (TUF)](https://theupdateframework.io/) ---
    secure software update framework.

------------------------------------------------------------------------

## Project 34 --- Network Protocol Analyzer & TCP/IP Stack

**Domain:** Computer networks, operating systems, protocol engineering\
**Difficulty:** Extreme\
**Primary languages:** C, C++, Rust, Go\
**Suggested scope:** Start with a packet analyzer; then implement
selected pieces of a simplified TCP/IP stack.

### Problem it solves

Network debugging often requires understanding what actually travels
over the wire. A protocol analyzer decodes packets and reconstructs
conversations. A stack implementation teaches how endpoints process
packets and maintain connection state.

### Major components

1.  **Capture:** Read packets from a file or authorized interface.
2.  **Link layer:** Parse Ethernet frames.
3.  **Network layer:** Decode IPv4/IPv6 and fragmentation.
4.  **Transport layer:** Decode TCP and UDP.
5.  **Protocol decoders:** Parse DNS, HTTP and TLS metadata.
6.  **Reassembly:** Reconstruct TCP byte streams.
7.  **Connection tracking:** Maintain state and sequence information.
8.  **Stack experiment:** Implement a small subset of packet handling
    and connection logic.

### Difficult engineering problems

-   Packet fragmentation.
-   TCP sequence numbers and acknowledgements.
-   Retransmission and duplicate packets.
-   Out-of-order delivery.
-   Checksums.
-   Connection lifecycle.
-   Congestion control.
-   Capture drops and high packet rates.

### Build sequence

-   Phase 1: Parse packet capture files.
-   Phase 2: Decode Ethernet, IP, TCP and UDP.
-   Phase 3: Reassemble TCP streams.
-   Phase 4: Add DNS and HTTP parsing.
-   Phase 5: Build a controlled packet-loss simulator.
-   Phase 6: Implement a limited protocol stack in a network namespace
    or isolated lab.

### Evidence to publish

-   Packets decoded per second.
-   Reassembly correctness.
-   Memory usage under high packet rates.
-   Behavior under packet loss and reordering.
-   Comparison against established packet analyzers.

### Research sources

-   [tcpdump repository](https://github.com/the-tcpdump-group/tcpdump)
    --- packet capture and analysis tool.
-   [gopacket repository](https://github.com/google/gopacket) --- Go
    packet decoding, construction and capture libraries.
-   [Wireshark repository](https://github.com/wireshark/wireshark) ---
    protocol dissectors and packet analysis.
-   [Build Your Own X: network
    stack](https://github.com/codecrafters-io/build-your-own-x) ---
    network stack implementation guides.
-   [Beej's Guide to Network Programming](https://beej.us/guide/bgnet/)
    --- socket programming fundamentals.

**Safety note:** Capture only traffic on systems and networks you own or
are explicitly authorized to inspect.

------------------------------------------------------------------------

## Project 35 --- Edge Computing Platform with WebAssembly

**Domain:** Distributed systems, runtime design, sandboxing, edge
computing\
**Difficulty:** Very high to research-level\
**Primary languages:** Rust, Go, JavaScript/TypeScript\
**Suggested scope:** Deploy small WASM modules to multiple local worker
nodes and route requests based on availability and latency.

### Problem it solves

Running every workload in a central cloud region can add latency and
increase network dependency. Edge computing moves selected computation
closer to users or data sources.

WebAssembly offers a portable binary format and a controlled runtime
environment for executing modules.

### Major components

1.  **Module registry:** Store versioned WASM modules.
2.  **Runtime:** Execute modules using a WASM runtime.
3.  **Sandboxing:** Control filesystem, network and system access.
4.  **Node agent:** Register nodes and report capacity.
5.  **Scheduler:** Place workloads based on latency and available
    resources.
6.  **Deployment:** Distribute module versions.
7.  **Caching:** Keep frequently used modules near execution nodes.
8.  **Observability:** Track cold starts, failures and resource
    consumption.

### Difficult engineering problems

-   Runtime isolation and capability boundaries.
-   Cold-start overhead.
-   Node discovery and health.
-   Placement and scheduling.
-   Deployment consistency.
-   State synchronization.
-   Network partitions.
-   Resource quotas and noisy neighbors.

### Build sequence

-   Phase 1: Execute a WASM module locally.
-   Phase 2: Add a module registry and versioning.
-   Phase 3: Run worker agents on multiple local machines or containers.
-   Phase 4: Add scheduling and health checks.
-   Phase 5: Add rolling deployment and cache management.
-   Phase 6: Introduce node failures and compare routing policies.

### Evidence to publish

-   Cold-start latency.
-   Request latency by node.
-   Scheduling overhead.
-   Recovery time after node loss.
-   Memory and CPU limits.
-   Deployment convergence time.

### Research sources

-   [Wasmtime repository](https://github.com/bytecodealliance/wasmtime)
    --- WebAssembly runtime implementation.
-   [Wasmtime documentation](https://docs.wasmtime.dev/) --- runtime,
    WASI and component model.
-   [wasmCloud repository](https://github.com/wasmCloud/wasmCloud) ---
    distributed WebAssembly application platform.
-   [WebAssembly Component
    Model](https://component-model.bytecodealliance.org/) --- component
    composition and interface design.

------------------------------------------------------------------------

# Part 4 --- Research and hiring-signal sources

This section separates **community opinions**, **open-source
implementation references** and **technical specifications**. They serve
different purposes.

## 4.1 Reddit and developer-community discussions

These discussions are useful for understanding what developers say makes
a portfolio project technically interesting. They are anecdotal and
should not be interpreted as a representative hiring survey.

1.  [What backend project would actually impress you in interviews? ---
    r/developersIndia](https://www.reddit.com/r/developersIndia/comments/1t2ha5n/what_backend_project_would_actually_impress_you/)\
    Discusses serious backend projects such as rate-limited gateways,
    job queues and notification systems, and asks what level of
    implementation depth is meaningful.

2.  [Java backend projects that stand out to recruiters? ---
    r/JavaProgramming](https://www.reddit.com/r/JavaProgramming/comments/1uyxpmv/java_backend_projects_that_stand_out_to_recruiters/)\
    Includes suggestions such as distributed task schedulers, custom
    framework components, API gateways and JVM internals. Also
    illustrates that recruiter attention and technical interviewer
    evaluation are not the same thing.

3.  [Looking for career advice ---
    r/Backend](https://www.reddit.com/r/Backend/comments/1y7pk1k/looking_for_career_advice/)\
    A recent early-career account describing hands-on platform
    responsibilities such as Kubernetes operations, queues, autoscaling,
    observability and SSO. Useful as an example of how production
    responsibility can be described, not as a template to claim work you
    have not done.

### How to read these discussions

Look for recurring engineering themes rather than copying the exact
project suggestions:

-   Reliability and recovery.
-   Concurrency and distributed state.
-   Performance measurement.
-   Operational visibility.
-   Security and access control.
-   Clear design trade-offs.
-   Real implementation rather than a superficial API wrapper.

Reddit votes are not hiring data. A post with many votes only indicates
engagement within that community.

## 4.2 Broad open-source learning catalogues

-   [Build Your Own
    X](https://github.com/codecrafters-io/build-your-own-x) --- guides
    for recreating databases, Docker, Git, network stacks, operating
    systems, compilers, search engines and more.
-   [CNCF Landscape](https://landscape.cncf.io/) --- discover
    cloud-native infrastructure projects and categories.
-   [CNCF Projects](https://www.cncf.io/projects/) --- project maturity,
    governance and ecosystem context.
-   [OSS Explorer](https://oss-explorer.com/) --- explore open-source
    mentorship and contribution opportunities.
-   [Google Summer of Code](https://summerofcode.withgoogle.com/) ---
    find organizations and project ideas suitable for mentored
    contributions.

## 4.3 How to study an open-source project properly

Do not only read the README. For each reference project:

1.  Read the architecture overview.
2.  Identify the core abstractions and data structures.
3.  Read the design documents or protocol specifications.
4.  Inspect the repository's module boundaries.
5.  Read tests for failure cases.
6.  Browse issues labelled `good first issue`, `help wanted` or
    equivalent.
7.  Read contribution guidelines.
8.  Run the project locally.
9.  Trace one real request or operation through the code.
10. Write down one design decision you would make differently and why.

A meaningful contribution to an established project can complement a
personal implementation. It shows that you can understand and work
within a codebase maintained by other engineers.

------------------------------------------------------------------------

# Part 5 --- How to turn a project into resume evidence

A technically ambitious project is not automatically a strong resume
project. It becomes strong when the implementation is demonstrable and
its claims are measurable.

## Minimum engineering deliverables

Every serious project should have:

-   A clear problem statement and scope.
-   Architecture diagram.
-   Component and data-flow explanation.
-   Design decision record or short technical write-up.
-   Automated unit and integration tests.
-   Failure-injection tests where relevant.
-   Reproducible benchmarks.
-   Security and limitations section.
-   Setup instructions.
-   Demo or recorded walkthrough.
-   A clean Git history and meaningful issues.

## What to measure

  -----------------------------------------------------------------------
  Project category                    Useful measurements
  ----------------------------------- -----------------------------------
  Database / storage                  Throughput, query latency, recovery
                                      time, disk usage, compression ratio

  Distributed systems                 Throughput, p95/p99 latency,
                                      recovery time, duplicate effects,
                                      consistency tests

  Networking                          Packets per second, loss,
                                      retransmission, connection setup
                                      latency

  Build systems                       Clean build time, incremental build
                                      time, cache hit rate,
                                      reproducibility

  Observability                       Ingestion rate, event loss, query
                                      latency, instrumentation overhead

  Security                            Unauthorized access tests,
                                      revocation time, signature
                                      verification, audit completeness

  Scheduling                          Queue wait time, utilization,
                                      fairness, job completion time

  Geospatial                          Query latency, index size,
                                      accuracy, spatial join throughput
  -----------------------------------------------------------------------

## Example of a defensible resume bullet

Weak:

> Built a distributed workflow engine using Go, Redis and PostgreSQL.

Stronger, once actually measured:

> Designed and implemented a durable workflow engine in Go with
> persistent execution history, worker leases, retry policies and crash
> recovery; validated recovery and idempotency through fault-injection
> tests and benchmarked throughput under concurrent workflows.

The second version is stronger because it explains the engineering work.
Add actual numbers only after measuring them.

------------------------------------------------------------------------

# Part 6 --- Suggested project combinations

Do not attempt all 35. Choose combinations that demonstrate different
kinds of engineering.

  -----------------------------------------------------------------------
  Portfolio         Project A         Project B         What the pair
  direction                                             demonstrates
  ----------------- ----------------- ----------------- -----------------
  Backend /         Durable Workflow  Mini Kafka (#12)  State, messaging,
  distributed       Engine (#27)                        retries, delivery
  systems                                               and failure
                                                        recovery

  Database / data   Database Engine   Columnar Database Transactional
  infrastructure    (#8)              (#26)             storage plus
                                                        analytical
                                                        execution

  Systems /         Container Runtime eBPF Profiler     Linux internals,
  low-level         (#11)             (#22)             isolation and
                                                        observability

  Platform          Job Scheduler     Observability     Workload
  engineering       (#9)              Platform (#15)    orchestration and
                                                        production
                                                        operations

  Networking        TCP/IP Stack      P2P               Protocols,
                    (#34)             Synchronization   connections,
                                      (#23)             transfer and
                                                        distributed state

  Security          Zero-Trust Engine Secrets Manager   Identity,
  engineering       (#31)             (#32)             authorization,
                                                        cryptography and
                                                        lifecycle
                                                        security

  Developer         Build System      Package Manager   Dependency
  infrastructure    (#30)             (#33)             graphs,
                                                        reproducibility
                                                        and supply-chain
                                                        integrity
  -----------------------------------------------------------------------

### My preferred combination for a broad software engineering portfolio

1.  **Database Engine (#8):** proves depth in data structures, storage,
    query execution and transactions.
2.  **Durable Workflow Engine (#27):** proves practical distributed
    systems engineering, recovery, queues and state management.
3.  **Optional open-source contribution:** contribute a meaningful fix
    or feature to a relevant established project.

This combination is broad without being random.

------------------------------------------------------------------------

# Part 7 --- Project selection checklist

Use this checklist before committing to a project.

-   [ ] I can explain the real problem without using buzzwords.
-   [ ] I understand the core algorithms or protocols I need to
    implement.
-   [ ] I have identified a small but meaningful first milestone.
-   [ ] I know which parts I will build myself and which libraries I
    will use.
-   [ ] I have a test strategy.
-   [ ] I have failure scenarios.
-   [ ] I can identify measurable performance goals.
-   [ ] I have reviewed at least one mature open-source implementation.
-   [ ] I can explain why my architecture is appropriate for the scope.
-   [ ] I can finish a demonstrable version before expanding it.

## Final recommendation

Treat these 35 projects as a research backlog, not a checklist to
complete.

For a strong portfolio after roughly one year of professional
experience, two deeply implemented projects are usually a better use of
time than many shallow clones. A meaningful open-source contribution can
add another dimension.

**The standard to aim for:** you should be able to explain the
architecture, implement the core mechanism, test failure modes,
benchmark the result, discuss trade-offs and identify what you would
change at larger scale.

That is what makes a project technically credible.
