# Distributed Job Queue
## Step 1: The Single-Process Queue
### Scope 

**In Scope:** One process, one thread, in-memory. A producer 
enqueues jobs; a worker loop pulls them one at a time and runs them to completion. 

**Explicitly out of scope for step 1**: concurrency/locks, networking, persistence to disk, retries, 
dead-letter handling, priorities, delayed/scheduled jobs, blocking/long-polling dequeue

## Functional Requirements

### Job Model

- Server-assigned unique 'id' - the queue assigns it on enqueue; clients do **not** supply it. A monotonic counter or UUID is acceptable.
- A 'type' (a string used to pick the handler)
- A 'payload' (arbitrary data)
- A status field
- An attempts counter (starts at 0)
- A results/error field
- Timestamps: a createdAt timestamp at minimum

## Status State Machine 
- **States**: PENDING, RUNNING, COMPLETED, FAILED
- A new job starts at PENDING 
- **Legal Transitions** 
  - PENDING -> RUNNING
  - RUNNING -> COMPLETED
  - RUNNING -> FAILED
- Everything else is illegal and must be rejected (raise/error), not silently allowed

### Queue (the broker)

-Should be defined as an **interface/abstract class** with an in memory implementation behind it. This is the one seam that gets swapped repeatedly 
later - do not hardcode a list everywhere. 
-**Operations** 
  - enqueue(type, payload) -> job_id
  - dequeue() -> job_id | None
  - size()
  - isEmpty()
- FIFO ordering strictly 
- dequeue() on an empty queue returns nothing (none/ null / empty-optional) - **non-blocking**. 
No busy-waiting, no exceptions for emptiness. 

### Worker 
- A **registry** mapping 'type -> handler function'
- A '' that pulls one job and processes it, and a '' loop that drains the queue.
- A **Processing:** mark 'RUNNING' (increment attempts), invoke the handler, mark 'COMPLETED' with a result on success.
- **Handler isolation is mandatory:** if a handler raises, the job goes 'FAILED' with the error captured, and the worker keeps going. A bad job must never crash the worker loop. 
This is the seed of the retry/DLQ logic later. 
- **Unknown 'type'** (no registered handler) -> job 'FAILED', loop continues.

### Known limitation to leave alone

Since there is no ack/persistence yet, a job that is 'RUNNING' when the process dies is lost. That's expected at step 1 and gets fixed in step 5.

## Test Cases 

### Queue 
1. Enqueue several jobs, dequeue them - order is FIFO
2. dequeue on an empty queue returns nothing (no raise, no hang)
3. size() and isEmpty() accurately tracks enqueue and dequeue. 
4. Two enqueue produces two distinct ids.

### State Machine 
1. A fresh job is 'PENDING'
2. 'PENDING' -> 'RUNNING' -> 'COMPLETED' succeeds
3. 'PENDING' -> 'RUNNING' -> 'FAILED' succeeds
4. An illegal transition (e.g. 'COMPLETED' -> 'RUNNING' or 'PENDING' -> 'COMPLETED') is rejected.
5. Attempts increments from 0 to 1 when a job enters 'RUNNING'.

### Worker 
1. A job with a working handler ends 'COMPLETED' with 'result' set. 
2. A handler that raises ends the job 'FAILED' with 'error' captured - and 'run()' still processes the next job.
3. A job with unregistered 'type' ends 'FAILED' and the worker continues. 
4. 'run()' on empty queue exits cleanly.

### Integration
1. Enqueue 3 jobs (2 valid, 1 whose handler throws), call 'run()' to drain. Assert: 2 COMPLETED, 1 'FAILED', queue empty, worker never crashed. 

## Definition of Done
- All 14 tests pass.
- The four pieces, 'Job', 'Queue' (interface + in mem implementation), 'Worker', and the handler register are cleanly seperated.
- State transitions are validated in **one place**.
- Handlers are isolated.