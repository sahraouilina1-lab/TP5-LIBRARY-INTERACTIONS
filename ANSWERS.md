# TP 5 – Answers and consistency

## Part E – Message consistency

The table checks the receiver operation and how the sender obtains the receiver. Constructor calls are shown as creation messages.

### `lend-copy.puml`

| Message | Operation of the receiver | How the sender reaches the receiver |
|---|---|---|
| `lendCopy(memberNumber, inventoryNumber)` | `LoanService.lendCopy(String, String)` | Librarian invokes the system service. |
| `find(memberNumber)` | `MemberRegistry.find(String)` | `LoanService` has the registry as a constructor-injected attribute. |
| `findCopy(inventoryNumber)` | `Catalog.findCopy(String)` | `LoanService` has the catalog as a constructor-injected attribute. |
| `today()` | private `LoanService.today()` | The service invokes itself; it reads its injected `Clock`. |
| `borrow(copy, today)` | `Member.borrow(Copy, LocalDate)` | The member is the value returned by `MemberRegistry.find`. |
| `<<create>> Loan(member, copy, today)` | `Loan` constructor/factory (`Loan.create`) | `Member` creates its own loan; the factory is package-private in the model. |
| `registerLoan(loan)` | `Copy.registerLoan(Loan)` | The copy is the `copy` parameter received by `Member.borrow`. |
| return `loan` | Return value of `Member.borrow` and `LoanService.lendCopy` | The created loan is returned along the call chain. |

### `return-copy.puml`

| Message | Operation of the receiver | How the sender reaches the receiver |
|---|---|---|
| `returnCopy(inventoryNumber)` | `LoanService.returnCopy(String)` | Librarian invokes the service. |
| `findCopy(inventoryNumber)` | `Catalog.findCopy(String)` | `LoanService` has the catalog attribute. |
| `getCurrentLoan()` | `Copy.getCurrentLoan()` | The copy is returned by `Catalog.findCopy`. |
| `today()` | private `LoanService.today()` | Self-message; the service has the injected clock. |
| `close(today)` | `Loan.close(LocalDate)` | The loan is returned by `Copy.getCurrentLoan()`. |
| `isLate(today)` | `Loan.isLate(LocalDate)` | The same loan returned by the copy. |
| `getMember()` | `Loan.getMember()` | The same loan returned by the copy. |
| `suspend(until)` | `Member.suspend(LocalDate)` | The member is returned by `Loan.getMember()`. |
| `firstReservation()` | `Copy.firstReservation()` | The copy is returned by the catalog. |
| `copyReturned()` | `Reservation.copyReturned()` | The reservation is returned by `Copy.firstReservation()`. |
| `notifyAvailable(r)` | `Mailer.notifyAvailable(Reservation)` | `LoanService` has the mailer as a constructor-injected attribute; the reservation is returned by the copy. |

## Questions

**(a)** The SSD describes the externally visible interaction between an actor and the system as one black box. The design sequence diagram opens the system operation and shows collaborating software objects and their messages. `lendCopy` implements the loan-registration system operation in the SSD (`registerLoan`).

**(b)** Injecting `Clock` makes time controllable in tests. A `TestClock` can be advanced deterministically, so due dates and suspensions can be tested without depending on the machine's real date. It also keeps time acquisition at the service boundary.

**(c)** `notifyAvailable` is asynchronous because returning a copy should not have to wait for the notification to be delivered. In Java it could be delegated to an `ExecutorService`, a message queue, or an event-driven mail adapter. The current interface call is synchronous at the Java method-call level; the arrow documents the intended asynchronous responsibility.

**(d)** `LoanService` obtains the member from the loan through `Loan.getMember()`. This creates a dependency from the service workflow to `Member` (and the model's `Loan` exposes that association).

**(e)** `Optional<Reservation>` expresses that a reservation may legitimately be absent when a copy is available. It is type-safe and makes the absence explicit, unlike a magic `String` or `null`.

**(f)** `FakeMailer` records messages, allowing tests to assert exactly what notification was requested without printing output, sending real email, or depending on an external mail system.

**(g)** The model needs a way to reserve/hold a particular returned copy for the member whose reservation became `AVAILABLE`. For example, the copy could enter a `RESERVED` state and be associated with that reservation/member, with an expiry date and a transition to `EXPIRED` if it is not collected. The current implementation marks the reservation available and sends a notification, but does not prevent another member from borrowing that copy first.

## Comparison with TD 5, Exercise 3

This implementation adds explicit model messages for `Copy.firstReservation()`, `Reservation.copyReturned()`, and the `Mailer` notification. The suspension is represented by `Member.suspend(until)`, and uses a controlled date. Exact differences from the TD 5 solution depend on the sequence diagram supplied in that TD; it was not included in the TP 5 material pasted here, so a line-by-line comparison cannot be asserted.
