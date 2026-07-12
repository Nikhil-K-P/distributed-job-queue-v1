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
