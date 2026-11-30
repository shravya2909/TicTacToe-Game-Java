# Tic-Tac-Toe

A pink Tic-Tac-Toe game for the desktop, written in plain Java with Swing. Play a friend on the same computer or take on a computer opponent, from a random mover to one that can't be beaten.

![A round of Tic-Tac-Toe won by X, with the winning column highlighted in green](docs/screenshots/win.png)

## Features

- **Two ways to play:** two players on one computer, or against the computer.
- **Three computer levels:** *Easy* plays random moves, *Medium* takes a win or blocks a loss when it can, and *Unbeatable* searches the whole game tree and never loses.
- **Scoreboard** that keeps wins and draws across rounds. The starting player alternates each round.
- **Winning line highlighted**, with a distinct colour for a draw.
- **No dependencies:** just a JDK (Java 11 or newer).

| New game | In progress | Against the computer |
|---|---|---|
| ![Empty board](docs/screenshots/new-game.png) | ![Round in progress](docs/screenshots/two-players.png) | ![A drawn game against the unbeatable computer](docs/screenshots/vs-computer-draw.png) |

## Run it

You need a JDK (Java 11 or newer).

With `make` (Linux, macOS, or Windows with `make` installed):

```bash
make run
```

Without `make`:

```bash
mkdir -p out/main
javac -d out/main $(find src/main/java -name '*.java')
java -cp out/main tictactoe.Main
```

On Windows PowerShell:

```powershell
mkdir out\main -Force
javac -d out\main (Get-ChildItem -Recurse src\main\java -Filter *.java).FullName
java -cp out\main tictactoe.Main
```

## How it works

The game logic is separate from the user interface, so it can be tested without opening a window.

| File | Role |
|---|---|
| `Board.java` | Immutable 3x3 board. Playing a move returns a new board. Detects wins and draws. |
| `Game.java` | A series of rounds: whose turn it is, the score, and alternating starters. |
| `ComputerPlayer.java` | The three difficulty levels. *Unbeatable* uses negamax search with alpha-beta pruning. |
| `GamePanel.java` | The Swing interface. |
| `Main.java` | Opens the window. |

The unbeatable player scores each position from the point of view of the player to move, and prefers quicker wins and slower losses. When several moves are equally good it picks one at random, so games don't always play out the same way.

## Tests

```bash
make test
```

The tests have no dependencies and cover every winning line, draws, illegal moves, scoring, and the computer players. For the unbeatable player the test plays **every possible sequence of human moves** against it, both as first and second player, and checks that it never loses.

## Regenerating the screenshots

The screenshots are made by a small script that plays scripted games and saves the window as PNG files. It needs a display; on a server without one, use a virtual display:

```bash
xvfb-run -a make screenshots
```

## Project layout

```
src/main/java/tictactoe/   game logic and Swing interface
src/test/java/tictactoe/   tests and the screenshot script
docs/screenshots/          images used in this README
Makefile                   build, run, test and screenshot commands
```
