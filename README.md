# Cash Management System

A Java-based cash management application for processing financial transactions and generating reports.

## Features

- Process account transactions and adjustments
- Generate clearing reports (CAD, CSD formats)
- Branch lookup and validation
- Exception handling for processing errors
- Support for multiple transaction types

## Prerequisites

- **Java**: 25 LTS (Latest Long-Term Support)
- **Maven**: 3.9.15 or higher
- **Operating System**: Windows/Linux/macOS

## Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/cashmanagement.git
   cd cashmanagement
   ```

2. Ensure Java 25 is installed and set as JAVA_HOME

3. Ensure Maven is installed and available in PATH

## Building the Project

```bash
mvn clean compile
```

## Running the Application

```bash
mvn exec:java
```

The main class is `com.cashmanagement.Main`.

## Running Tests

```bash
mvn clean test
```

Tests use JUnit Jupiter 5.9.2.

## Project Structure

```
cashmanagement/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/cashmanagement/
│   │   │       ├── Main.java
│   │   │       ├── constants/
│   │   │       │   ├── AccountStatus.java
│   │   │       │   ├── BranchCodes.java
│   │   │       │   ├── ExceptionType.java
│   │   │       │   └── TransactionCodes.java
│   │   │       ├── exception/
│   │   │       │   └── ProcessingAbortException.java
│   │   │       ├── model/
│   │   │       │   ├── AccountRecord.java
│   │   │       │   ├── AccountTotals.java
│   │   │       │   ├── AdjustmentRecord.java
│   │   │       │   ├── ClearingMainRecord.java
│   │   │       │   ├── ClearingTransactionRecord.java
│   │   │       │   ├── ExceptionRecord.java
│   │   │       │   ├── NarrativeCodeFlags.java
│   │   │       │   └── TransactionEntry.java
│   │   │       └── service/
│   │   │           ├── BranchLookupService.java
│   │   │           ├── FileService.java
│   │   │           ├── NBLP400ZService.java
│   │   │           ├── NBLP410ZService.java
│   │   │           ├── NBLP420ZService.java
│   │   │           ├── NBLP440ZService.java
│   │   │           └── SimpleFileService.java
│   │   └── resources/
│   └── test/
│       └── java/
├── data/
│   ├── accounts.csv
│   └── transactions.csv
├── output/
│   ├── CAD600.txt
│   ├── CSD400.txt
│   ├── CSD440.txt
│   └── CSD870.txt
├── pom.xml
└── README.md
```

## Data Files

- `data/accounts.csv`: Account information
- `data/transactions.csv`: Transaction data
- `output/`: Generated report files

## Dependencies

- JUnit Jupiter 5.9.2 (for testing)

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Authors

- Rushimon Arigela

## Acknowledgments

- Built with Java 25 LTS
- Uses Maven for build management
- JUnit for testing framework

---

**Last Updated**: May 11, 2026  
**Java Version**: 25 LTS  
**Build Tool**: Maven 3.9.15