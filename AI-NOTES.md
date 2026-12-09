# AI Notes

## Tools I used

I used Claude to help me with my code. Claude helped me by giving me hints, explanations, and test values. I never asked Claude for the full code, only hints that could help me. Claude also chose and explained the stat formulas and starting constants. I changed several constants and added a hitter/pitcher choice. It never ran my code (it could not compile Java in its environment), so every result was checked by me running the program.


## What it got right

- It broke the project into small steps with test values I could check by hand; for example a 130 wRC+ over 650 PA should give about 4.4 WAR. 
- It warned me about integer division (`100` versus `100.0`) before I wrote the hitter formula.
- It found several bugs in code I pasted: a `printf` format of `%.1M`, a variable declared inside the loop that never accumulated, and a total with no starting value.
- It explained concepts I didn't know

## What it got wrong

### Failure 1: the aging decline double-counted for older players

- **What I asked for:** A contract predictor based of stats from a season, with a decline after age 30.
- **What it gave me:** A loop that counted years of decline as the player's age that year minus 30, no matter how old he already was. It was only tested on a 27-year-old, so it looked right.
- **Why it was wrong:** A player's starting WAR already reflects his current age, so the code double-counted decline for anyone over 30. I entered Matthew Boyd (age 35, estimated WAR 1.51) and year 1 came out at -1.5 WAR, and the salary floor hid it by showing $0.78M, though he really got about 13 million. Seiya Suzuki (age 31, 4.55 WAR) dropped to 3.6 in year 1, a full 1.0 too low.
- **How I figured out it was wrong:** I ran real players instead of the test case, and the projected WAR in year 1 fell far below the starting WAR. I noticed the mismatch, and Claude found the cause after I pasted the output.
- **How I fixed it:** I count decline from whichever is later, his current age or 30: `ageThatYear - Math.max(age, DECLINE_START_AGE)`. Suzuki's 5-year total went from $115.60M to $138.62M.

### Failure 2: a test value stated too confidently

- **What I asked for:** Expected outputs for my test lines.
- **What it gave me:** It said a hitter with 100 wRC+ over 600 PA would print exactly 2.0 WAR.
- **Why it was wrong:** My `REPLACEMENT_RUNS_PA` constant is 0.0333, a rounded version of 1/30. So 600 × 0.0333 is 19.98 runs, and the result is 1.998 WAR, not exactly 2.0.
- **How I figured out it was wrong:** Claude corrected itself in a later message, before I could rely on it. 
- **How I fixed it:** I changed my expected value to about 2.0 (1.998), and I now treat "exactly" claims about rounded constants with suspicion.

### An open question I didn't resolve

Claude gave me 20 runs per 600 plate appearances as the replacement-level credit. A later search turned up a source saying FanGraphs defines it as 17.5. I kept it at 20 and haven't verified which is right.

## What I had to understand myself

- **Modeling choices only I could make:** I dropped regression to the mean, so a single hot season counts fully. I chose $8.5M per WAR and 0.5 WAR of decline per year. The agent can't tell me whether those are right. I had to compare the output with real contracts and judge it myself, and one comparison isn't enough to trust.
- **Where "just ask again" stopped working:** [Write your own answer. Think about the point where you had to decide whether a number looked believable.]

## What I'd do differently

- Test older players and real contracts from the first run, not only the tidy case the agent suggested.
- Keep a table of real contracts to compare against, and avoid adjusting constants to match one player.
- Add previos seasons so you can get a better value of the player and if he only had one good season.
