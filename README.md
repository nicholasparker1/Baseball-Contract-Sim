# Baseball Contract Simulator

A command-line Java program that estimates a player's WAR from his stats, then prices a multi-year contract using an aging curve.

## What it does

You enter a player's age, say whether he is a hitter or a pitcher, and type in a season of stats. The program:

1. Estimates his WAR (wins above replacement) with a simplified formula. Hitters use wRC+, plate appearances, stolen bases, caught stealing, and errors. Pitchers use a FIP-based formula built from strikeouts, walks, hit batters, home runs, and innings pitched.
2. Asks how many years the contract should be.
3. Projects his WAR for each year, with a decline of 0.5 WAR per year after age 30.
4. Prices each year at a set dollars-per-WAR rate that grows 4% a year, never below the league minimum, and prints the total and average per year.

This is an estimate built on rough assumptions, not an official valuation. See "Assumptions" and "Known limitations" below.

## Screenshot

<img width="762" height="492" alt="image" src="https://github.com/user-attachments/assets/7aff89f2-10bd-4d14-95cb-32871eda1340" />

## How to run it

You need a JDK (Java Development Kit), version 8 or newer. Check with javac -version. If it isn't installed, download one from https://adoptium.net, then close and reopen your terminal.

1. Download or clone this repository, and open a terminal in its folder.
2. Compile: `javac Contracts.java`
3. Run: `java Contracts`


**Tips for entering stats**
- Get stats from FanGraphs or Baseball Reference.
- Enter the player's **current** age, not the age he will be during the contract.
- Pitchers: enter walks **without** intentional walks. Baseball writes innings like 126.1 to mean 126 and one third, so enter 126.33.
- Use whole numbers or decimals. Letters or blank input will crash the program (see below).

## Assumptions

These values are my own choices or approximations, set as constants at the top of `Contracts.java`. Change them and recompile to see how the output moves.

| Constant | Value | Meaning |
|---|---|---|
| `DOLLARS_PER_WAR` | 8.5 | $M paid per projected win |
| `MARKET_INFLATION` | 0.04 | yearly growth in the price per win |
| `MIN_SALARY` | 0.78 | salary floor, $M |
| `DECLINE_PER_YEAR` | 0.5 | WAR lost per year of age after 30 |
| `RUNS_PER_WIN` | 10.0 | runs needed for one extra win |
| `REPLACEMENT_RUNS_PA` | 0.0333 | replacement-level credit, about 20 runs per 600 PA |
| `FIP_CONSTANT` | 3.20 | yearly FIP constant (approximate, changes each season) |

## Known limitations

- Hitter WAR ignores defense (beyond errors), park factors, and position.
- Pitcher WAR skips park factors, the infield-fly adjustment, and leverage for relievers.
- It uses a single season of stats, with no averaging across years and no regression toward average.
- Real contracts also depend on payroll, deferrals, opt-outs, and negotiating leverage, which this does not model.
- Non-numeric input crashes the program, and contract length is not range-checked.

## What I'd add next

- Average the last three seasons and regress toward the mean so one hot year doesn't dominate.
- Add a positional adjustment and baserunning/defense inputs to improve WAR estimates.
- Handle bad input with a retry loop instead of crashing.
- Read players from a CSV so many contracts can be tested and compared at once.
