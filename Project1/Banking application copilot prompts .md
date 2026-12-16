Input:

```
Review my codebase for potential code smells, including duplicate code, long methods, tight coupling, poor naming, and violations of SOLID principles. Identify issues, explain why they're problematic, and suggest improvements without rewriting my code.
```

Output

```
Key findings
1. BankingOperations is a God class — High severity DONE
BankingOperations.java handles customer validation, SQL access, account mapping, transaction management, monetary operations, balance updates, and console output. At 551 lines, this makes the class difficult to understand, test, and change.
Why it is problematic: One change can affect unrelated responsibilities, and the database implementation cannot be replaced or isolated for testing.
Suggested improvement: Split responsibilities into customer/account/transaction repositories, a banking service, and a console presenter.
-
2. Tight coupling to static JDBC infrastructure — High severity
Several methods directly call DBConnection.getConnection(), preventing the service from depending on abstractions.
This violates Dependency Inversion Principle: high-level banking logic depends on JDBC infrastructure rather than injected repositories or a data source abstraction.
Suggested improvement: Introduce interfaces such as CustomerRepository, AccountRepository, and TransactionRepository, with JDBC implementations behind them.
-
3. Console concerns leak into the operations layer — High severity
viewCustomerDetails and viewTransactionHistory print directly to System.out.
Why it is problematic: The same class cannot easily support a web UI, REST API, or tests that require returned data.
Suggested improvement: Have banking operations return domain data and leave formatting/output in Main.java.
This also conflicts with Single Responsibility Principle.
-
4. Customer validation is duplicated — Medium severity
Name, email, and phone validation appears in both createCustomer and Main.java.
Why it is problematic: Changing a rule requires two updates and allows the UI and database path to drift apart.
Suggested improvement: Keep one validation implementation in the domain model or a dedicated validator. The console methods should only handle re-prompting.
-
5. Monetary values use double — High severity
Account and transaction balances use double throughout Account.java and Transaction.java, even though database operations convert values to BigDecimal.
Why it is problematic: Floating-point calculations can introduce rounding errors and large or small decimal values can behave unexpectedly.
Suggested improvement: Use BigDecimal consistently for balances and amounts, including model fields and account operations.
-
6. Balance operations are vulnerable to lost updates — High severity
deposit, withdraw, and transferMoney:
Read the balance.
Calculate a new balance in memory.
Later issue an UPDATE.
Two concurrent withdrawals can both read the same balance and one update can overwrite the other's result.
Suggested improvement: Perform atomic conditional updates or lock the affected account rows during the transaction. Withdrawal updates should verify available funds in SQL or within a locked transaction.
-
7. Repeated transaction boilerplate — Medium severity
Each money operation manually:
Calls DBConnection.getConnection()
Disables auto-commit
Updates one or more balances
Inserts transactions
Commits or rolls back
Closes the connection
This is duplicate code that is easy to make inconsistent.
Suggested improvement: Extract a transaction executor or repository method that owns connection, commit, rollback, and cleanup behavior.
-
8. Account type logic relies on instanceof and string matching — Medium severity
insertAccount uses instanceof, while mapAccount manually checks "Savings" and otherwise creates a CurrentAccount.
Why it is problematic: A new account subtype requires updates in multiple branches, making the code less compliant with Open/Closed Principle.
Suggested improvement: Give Account a type/property abstraction or introduce a polymorphic account-type mapper.
-
9. The main menu is a long switch-based method — Medium severity
main combines input, dispatch, success messages, and exception handling for all menu choices.
Suggested improvement: Extract menu actions or command handlers so each menu option has a small, focused method.
-
10. Interface is broader than some callers need — Low-to-medium severity
BankOperations combines customer, account, money, and transaction operations.
The interface also exposes display operations rather than data-focused methods. This weakens Interface Segmentation Principle for clients that only need one banking responsibility.
Suggested improvement: Split it into smaller interfaces or separate services for customer management, account management, and transactions. Use the smaller interfaces where only one capability is needed.
-
11. Reference numbers are process-local and may not be durable — Low severity
nextReference uses an in-memory int that resets when the process restarts.
Why it is problematic: Transaction references restart at DEP-1 or TRF-1, and concurrent application instances may generate duplicates.
Suggested improvement: Generate references in the database or a dedicated durable reference service, and enforce uniqueness if references are expected to be unique.
-
Minor issues
SavingsAccount.java and CurrentAccount.java contain only constructors and inherit everything. This is acceptable if the account types are intended to gain distinct behavior later; otherwise, an account type enum may be a simpler model.
Model classes expose many setters, including balance/customer-ID mutation. Restricted or reduced mutability would better preserve invariants.
Inline SQL constants and column names could eventually become repository/mapper maintenance issues.

```

Input:

```
Improve the input validation throughout the Banking Management System.

Currently, some invalid customer information is accepted. For example, a customer name containing special characters such as $, @, or # can be inserted into the database.

Implement stricter validation with the following requirements:

1. Customer Name

Require both a first name and a last name.

Allow alphabetic characters only, with spaces separating the first and last name.

Reject numbers and special characters.

Valid example: John Doe

Invalid examples: J@hn D#e, John123 Doe, $John Doe

Normalize the name to lowercase before storing it in the database. For example, John Doe should be stored as john doe.
2. Email

Validate that the email follows a valid email format.

Normalize the email to lowercase before storing it.
3. Phone Number

Require exactly 10 digits.

Reject letters and special characters.
4. Validation and Data Storage

Perform validation in BankingOperations before calling repository methods.

Normalize applicable input values before inserting or updating database records.

Do not rely solely on validation in Main.java, since validation should also work when operations are called directly.

Ensure invalid input never reaches the database.
5. Testing

Update or add JUnit tests covering valid and invalid inputs.

Include edge cases such as empty strings, whitespace, special characters, and incorrectly formatted values.
Important constraints:

Review the existing implementation before making changes.

Reuse existing validation methods where possible to avoid duplicated code.

Do not modify unrelated banking functionality, database schemas, or repository behavior.

Preserve existing exception handling and passing tests.

Explain which files you changed and summarize the validation rules implemented.

Ask for my approval before making any changes
```

Output:

```
Implemented after your approval.

CustomerValidator.java: Names must have two alphabetic parts; emails must match the validated format; phone numbers must be exactly 10 digits.
BankingOperations.java: Validates before repository calls; trims and lowercases names/emails before storage, and normalizes repeated spaces in names.
BankingOperationsTest.java: Covers valid normalization, invalid and edge-case inputs, and confirms invalid details don’t reach customer repository methods.
Verification: mvn test passed — 19 tests, no failures.
```

Input:

```
Add concise comments to each test file in src/test/java explaining:
What the test class tests.
Why the tests are important.
How the main test cases verify the expected behavior.
Avoid commenting on obvious code or every individual line. Keep comments beginner-friendly and focused on explaining the testing logic. Do not modify test behavior or production code.

```

Output:

```
Added concise class-level comments to the test classes and shared test support, explaining their purpose and what the main cases verify. No test behavior or production code changed.

Updated: BankingOperationsCustomerTest.java, BankingOperationsAccountTest.java, BankingOperationsTransactionTest.java, BankingOperationsTestSupport.java, and SavingsAccountTest.java.

git diff --check passed. Tests were not rerun because this change only adds comments.
```

