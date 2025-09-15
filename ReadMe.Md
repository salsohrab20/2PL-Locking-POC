# 2PL Locking PoC

Proof-of-concept for **Two-Phase Locking (2PL)**, demonstrating locking behaviour for database / transaction coordination under concurrent workloads.

Repo: [https://github.com/salsohrab20/2PL-Locking-POC](https://github.com/salsohrab20/2PL-Locking-POC) ([GitHub][1])

---

## Table of Contents

* [What is this](#what-is-this)
* [Features](#features)
* [Tech Stack](#tech-stack)
* [Prerequisites](#prerequisites)
* [Setup & Running Locally](#setup--running-locally)
* [How it Works](#how-it-works)
* [Examples / Usage](#examples--usage)
* [Extending / Next Steps](#extending--next-steps)
* [Contributing](#contributing)
* [License](#license)

---

## What is this

This project is a minimal prototype to show how Two-Phase Locking (2PL) works in practice:

* how locks are acquired / held / released during transactional operations;
* how concurrent transactions interact under lock contention;
* basic behaviours such as deadlock / blocked waits (depending on implementation).

It can be used to experiment, teach, or validate locking strategies in a simple Java / Maven environment. ([GitHub][1])

---

## Features

* Transaction abstraction with locking on shared resources (rows / objects)
* Support for concurrent operations to simulate realistic workloads
* Demonstration of contention and waiting behaviour
* Clean, lightweight code base (no heavy infrastructure) ([GitHub][1])

---

## Tech Stack

* Java (Maven) ([GitHub][1])
* Probably plain threads / concurrency utilities in Java (locks / synchronized / etc)
* Build tools: Maven wrapper included (`mvnw`) ([GitHub][1])

---

## Prerequisites

* Java (version matching project setup; JDK 11+ is typical)
* Maven (or use included wrapper to avoid installing globally)
* (Optional) IDE for development and debugging

---

## Setup & Running Locally

1. Clone the repository:

   ```bash
   git clone https://github.com/salsohrab20/2PL-Locking-POC.git
   cd 2PL-Locking-POC
   ```

2. Build:

   ```bash
   ./mvnw clean package
   # or
   mvn clean package
   ```

3. Run:

   Depending on how the project is configured, this might be:

   ```bash
   ./mvnw exec:java
   # or
   java -jar target/<artifact-name>.jar
   ```

   (Adapt command if you have a `main` class / entry point different from default.)

---

## How it Works

Here is the general idea of how the 2PL behaviour is implemented in this PoC:

* **Lock acquisition phase**: before accessing shared data, a transaction acquires the necessary locks (e.g. read or write).
* **Operation execution**: transaction runs its logic while holding locks.
* **Lock release phase**: once transaction is done (committed or aborted), it releases the locks.

You can simulate multiple concurrent transactions to see:

* Waiting when someone else holds the lock
* Possible deadlocks if two transactions each hold locks needed by the other (if implemented)
* Throughput degradation under contention

---

## Examples / Usage

*(You’ll want to fill in the names of classes, methods, sample runs)*

* Run a test or main class which spawns multiple threads, each performing operations that require locks.
* Observe console logs / outputs where transactions block / wait for locks.
* Optionally introduce delays / sleep times to exaggerate contention.

If any sample inputs / configuration are provided (e.g. how many threads, lock types, test scenarios), include .http file or script examples here.

---

## Extending / Next Steps

Ideas for improvements:

* Add deadlock detection / resolution
* Support for lock timeouts
* More flexible lock granularity (row / table / object)
* Metrics: time waiting, throughput under different loads
* Persist state or simulate in a distributed setting
* Add tests (unit, integration)
* Optionally wrap this as a library for reuse

---

## Contributing

1. Fork this repo
2. Create a feature branch (`feat/add-something`, `fix/…`)
3. Write code, add tests & update README with any new behaviour
4. Open a Pull Request with description

---

