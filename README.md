# A2-XinyangDong — Theme Park Attraction and Visitor Management System

PROG2004 Object Oriented Programming, Assessment 2.
Author: Xinyang Dong (25258567)

A console-based backbone for a theme park: staff operate attractions, visitors queue for
them, attractions serve visitors in cycles, the park manages all of its attractions at
once, the whole state can be backed up and restored, and several attractions can run at
the same time. There is no user interface — the scripted simulation in
`AssignmentTwo.main` is the "user", and the console output is the only window into the
running system.

---

## 1. How to build and run

The project uses only the Java standard library and no build tool is required.

```
cd A2-XinyangDong
javac -d out src/*.java
java -cp out AssignmentTwo
```

Verified with `javac --release 11 -Xlint:all` — compiles with **zero warnings**, and the
simulation runs to completion (about 260 lines of output, see `console-output.txt`).

In an IDE: open the folder as a project, mark `src` as the source root, and run
`AssignmentTwo`.

---

## 2. Files

| File | Responsibility |
|---|---|
| `Person.java` | Abstract root of the people hierarchy: id (digits only), name, age, and all validation |
| `Staff.java` | A staff member: position, years of service, and `performInspection(Inspectable, String)` |
| `Visitor.java` | A visitor: ticket type, loyalty points, natural order by age, equality by id |
| `Inspectable.java` | Interface shared by anything that can be inspected (ride, toilet, future facilities) |
| `Attraction.java` | Abstract shared backbone: id, name, waiting line, visit history, operator, batch size, cycle count, template `runCycle()` |
| `Ride.java` | A ride: runs only when open and somebody is waiting; implements `Inspectable` |
| `Show.java` | A show: runs with an operator even to an empty house; not inspectable |
| `Toilet.java` | A facility: not an attraction, but inspectable |
| `Park.java` | All attractions, lookup by id, seats report, distinct visitors, park-wide total |
| `ParkFileManager.java` | Save and load the whole park as one text file, with error handling |
| `AssignmentTwo.java` | `main`, divided into eight commented parts |

---

## 3. Design decisions

### Part 1 — People

`Person` is abstract and owns the state and the rules: the id must match `\d+`, the name
must not be blank, the age must be 0–120. Every field is private and only reachable
through getters and validating setters, so no caller can put an object into an invalid
state. Validation lives in private static helpers rather than in the setters, because a
constructor must not call an overridable method while the object is still being built.

Each subclass overrides `toString()` and calls `super.toString()`, so printing a visitor
shows every detail on one line.

`Visitor` implements `Comparable<Visitor>` with age as the natural order (the id breaks
ties, so the order is consistent). It also overrides `equals`/`hashCode` on the id only:
two objects that describe the same person are equal, which is what stops a visitor being
counted twice later.

Both classes offer a second, shorter constructor (a day pass with no loyalty points; a new
attendant with no service years) because a sensible default saves the caller from
inventing values that the park does not need.

### Part 2 — Attractions, operators and inspections

Everything a ride and a show have in common lives once in `Attraction`: id, name, waiting
line, visit history, operator, capacity per cycle and cycle count. The class is abstract so
nobody can create an attraction that is neither a ride nor a show.

The two kinds differ in exactly one rule, so the rule is the only thing each subclass
supplies: `getBlockingReason()` returns `null` when a cycle may run, or the reason it may
not. `Show` always returns `null`; `Ride` refuses when it is closed or when nobody is
waiting. The operator check is common to both and stays in the shared template.

A ride must be inspected and a toilet must be inspected, but they share no ancestor, so
inspection is an interface (`Inspectable`) rather than a superclass: `beginInspection()`,
`recordInspectionResult(Staff, String)`, `endInspection()`, `isClosed()`,
`getLastInspectionResult()` and a readable name. `Staff.performInspection` accepts any
`Inspectable`, so one method inspects a ride today and a car park tomorrow. The contract
contains nothing about queues or cycles — a toilet could not honour those.

### Part 3 — Waiting line

`ArrayDeque<Visitor>` used as a queue: `addLast` to join, `pollFirst` to serve. It is
first-in-first-out by construction, has no fixed capacity, and both ends are O(1). An
`ArrayList` would need shifting on every removal from the front, and a `PriorityQueue`
would serve by priority instead of by arrival, which is wrong here. Every operation logs
what it did, including the case where nobody is waiting.

### Part 4 — Visit history

`ArrayList<Visitor>`: the history grows, and the same visitor may legitimately appear more
than once (they can ride twice), so a `Set` would be wrong here. Traversal uses the
for-each loop. `contains` relies on `Visitor.equals`, so "already served" means "same
person", not "same object".

Two orderings: the history is copied into an `ArrayList` and sorted with
`Collections.sort(copy)` for age (natural order), and with an explicit
`Comparator<Visitor>` for name-then-age. The comparator is independent of the natural
order, so both orderings can coexist.

### Part 5 — Operating an attraction

`runCycle()` is a **template method** in `Attraction` and is `final`: check the operator,
ask the subclass' rule, take up to `capacityPerCycle` visitors from the front of the line
into the history, increment the cycle count, update the park-wide total, and log the whole
thing. A ride therefore refuses with a reason in three cases (no operator, empty queue,
closed for inspection); a show refuses only without an operator and counts an empty
performance as a cycle. Capacity per cycle is a field of `Attraction`, set by each
subclass through its constructor.

### Part 6 — Managing the park

`HashMap<String, Attraction>` maps id to attraction, so lookup is one step instead of a
scan. Seats served is `history.size()` per attraction — a repeat visitor counts again.
Distinct visitors is the size of a `HashSet<Visitor>` filled from every history, so a
visitor who attended three attractions is counted once, thanks to `equals`/`hashCode`.

### Part 7 — Backup and restore

One text file, one record per line, values separated by `|`, each line starting with a
record type (`PARK`, `STAFF`, `VISITOR`, `RIDE`, `SHOW`, `WAITING`, `HISTORY`). One file
(rather than one per attraction) because the park is restored as a whole and a day's data
is small. People are written once and referenced by id, so nothing is duplicated.

Loading is two passes: people and attractions first, then the `WAITING`/`HISTORY`
references, because a reference may appear before the record it points at. Every read and
write uses try-with-resources, so the file is closed on success and on failure. A missing
file, an unreadable file and a malformed line are each reported; a malformed line is
skipped and counted, so one damaged record does not lose the rest of the park. Restoring
also rebuilds operators, cycle counts and a ride's closed/open state, and the restored
park can immediately run another cycle.

### Part 8 — Running the park

`Executors.newFixedThreadPool(2)` takes one job per attraction instead of a hand-made
`Thread` per attraction; `shutdown()` + `awaitTermination` is how `main` waits for all of
them, and `Future.isDone()` confirms each job finished. Every cycle adds its served count
to a single `AtomicInteger` owned by the park — `count = count + served` from two threads
could lose an update, an atomic `addAndGet` cannot.

---

## 4. Collections summary

| Collection | Where | Why |
|---|---|---|
| `ArrayDeque` | waiting line | FIFO, unbounded, O(1) at both ends |
| `ArrayList` | visit history | ordered, growable, duplicates allowed |
| `HashMap` | park attractions | direct lookup by id in one step |
| `HashSet` | distinct visitors | uniqueness via `equals`/`hashCode` |
| `LinkedHashSet` | backup writer | stable file order plus no duplicate people |
| `LinkedHashMap` | restore, attractions by id | keeps the file's order while loading |

---

## 5. The four pillars in this code (for the video)

| Pillar | Where to point |
|---|---|
| Encapsulation | `Person`: private fields, validating setters, immutable id |
| Inheritance | `Person` → `Staff` / `Visitor`; `Attraction` → `Ride` / `Show` |
| Polymorphism | `Attraction.runCycle()` overriding `getBlockingReason()`; `Inspectable` used by `Staff.performInspection`; `getType()` per subclass |
| Abstraction | abstract `Person` and `Attraction`; `Inspectable` contract hiding ride/toilet detail |

---

## 6. Console output

`console-output.txt` is a full run of the program, produced with the commands in
section 1. Every state change is logged with a `[TAG]` prefix (`[LINE]`, `[CYCLE]`,
`[HISTORY]`, `[OPERATOR]`, `[INSPECTION]`, `[PARK]`, `[BACKUP]`, `[RESTORE]`,
`[THREAD]`), so the simulation can be followed from the output alone.

`park-backup.txt` and `park-corrupted.txt` are created by Part 7 when the program runs; they
are safe to delete, as the program recreates them.