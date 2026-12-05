# ChessApp — JavaFX Chess Board Prototype

## Project and team
- **Course:** CS3354 — Java OOP Project, Phase 2
- **Team members:** [Add all names]
- **GitHub repository:** [Paste repository URL]
- **Final branch / commit:** [Add branch and commit hash]

## Overview
ChessApp is a Java desktop prototype that renders an interactive 8 × 8 chessboard using JavaFX. It includes chess-piece classes, board/grid models, piece sprites, mouse interaction, candidate-move highlighting, and board operations for placing, moving, and capturing pieces. The project builds on the Phase 1 board and piece implementation.

**Scope:** This repository should be described as a board prototype, not a complete rules-compliant chess engine, unless the final code has been extended and tested to support the missing rules.

## Features present in the source
- JavaFX rendering of an 8 × 8 board and sprites for both colors.
- Abstract `Piece` base class and color-specific subclasses for the standard piece types.
- `ChessBoard` and `GridSpace` classes for board state and square operations.
- `SelectionManager` and `SelectionGenerator` for selection, mouse interaction, and candidate-move highlighting.
- Board operations for placing, moving, and capturing pieces.
- Source Javadoc and generated HTML API documentation under `docs/api/`.

## Limitations
- The current `ChessTester` entry point starts with an empty board so pieces can be placed from selection shelves.
- Check, checkmate, stalemate, castling, en passant, pawn promotion, and full king-safety enforcement are not implemented as a complete rules system.
- Board-level state/display operations do not independently enforce every chess rule.
- The alternate `App` entry point contains a machine-specific absolute sprite path; test and document the entry point you actually use.
- Some debugging output remains.
- [Add other limitations discovered during final verification.]

## Requirements
- Windows is recommended because the current scripts and sprite paths use Windows-style paths.
- JDK 25 (or another JDK compatible with the JavaFX SDK used).
- JavaFX SDK 27 with `javafx.controls` and `javafx.media`.

## Setup and run
1. Install a compatible JDK.
2. Download/extract JavaFX SDK 27.
3. Open the repository root (the directory containing `src`, `run.bat`, and `chessTester.bat`).
4. Update the JavaFX SDK path in the relevant `.bat` script for your machine.
5. Run `chessTester.bat` from the project root. Verify this script is the correct launch path for your final build.

The scripts currently reference a path similar to `C:\Users\Cesar\javafx-sdk-27\lib`. Change it on another machine.

## Project structure
```text
src/
├── App.java
├── ChessTester.java
└── includes/
    ├── chessBoard/
    │   ├── ChessBoard.java
    │   ├── GridSpace.java
    │   └── ChessBoardTester.java
    └── chessPieces/
        ├── Piece.java
        ├── Pawn.java, Rook.java, Knight.java, Bishop.java, Queen.java, King.java
        ├── White*.java / Black*.java
        ├── SelectionManager.java
        └── SelectionGenerator.java
```

## Testing
Record only tests actually performed. Include steps, expected results, actual results, and pass/fail outcomes in the report.

| Test | Expected result | Actual result / status |
|---|---|---|
| Place a piece from selection shelf | Piece appears on selected square | [Fill in after running] |
| Select a piece | Candidate destinations are highlighted where supported | [Fill in after running] |
| Make a supported move | Board and piece position update | [Fill in after running] |
| Capture opposing piece | Captured sprite is removed | [Fill in after running] |
| Try an invalid/unsupported action | No unintended board change | [Fill in after running] |
| Test a board edge/corner | Coordinates remain in bounds; no crash | [Fill in after running] |

## Design and Phase 1 reuse
The project separates board state (`ChessBoard`), square representation (`GridSpace`), piece behavior (`Piece` and subclasses), and selection/UI interaction (`SelectionManager`, `SelectionGenerator`).

- **Phase 1 code reused:** [Identify exact Phase 1 classes/methods retained.]
- **Design improvement in Phase 2:** [Describe a real refactor, the problem it addressed, and how it improved the design.]

## Javadoc
- HTML entry point: [`docs/api/index.html`](docs/api/index.html)
- To regenerate, update the JavaFX SDK path in `generate-javadoc.bat`, then run it from the repository root.
- Confirm `docs/api/index.html` opens and matches the final source.

## AI-use disclosure
AI assistance was used to help prepare/edit submission documentation and discuss code organization. Revise this statement to accurately describe all AI use, including any source-code assistance. The team must review and verify the final materials.
