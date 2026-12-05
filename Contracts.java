import java.util.Scanner;

public class Contracts {
static final Scanner keyboard = new Scanner(System.in);

        //constants for contracts
        static final double DOLLARS_PER_WAR = 8.5;
        static final double MARKET_INFLATION = 0.04;
        static final double MIN_SALARY = 0.78;
        static final double DECLINE_PER_YEAR = 0.5;
        static final int DECLINE_START_AGE = 30;
        static final int MAX_YEARS = 10;
        static final double MIN_USEFUL_WAR = 1.0;
        //hitting constants
        static final double SB_RUNS = 0.2;
        static final double CS_RUNS = -0.4;
        static final double ERROR_RUNS = -0.5;
        static final double RUNS_PA = 0.115;
        static final double REPLACEMENT_RUNS_PA = 0.0333;
        static final double RUNS_PER_WIN = 10.0;
        //pitcher constants
        static final double LEAGUE_FIP = 4.20;
        static final double FIP_CONSTANT = 3.20;
        static final double REPLACEMENT_WINS_PER_9 = 0.12;


        
        //hitter contracts
        static double hitterWar(double wrcPlus, double pa, double sb, double cs, double errors) {
            double battingRuns = (wrcPlus - 100) / 100.0 * RUNS_PA * pa;
            double replacementRuns = REPLACEMENT_RUNS_PA * pa;
            double baserunningRuns = sb * SB_RUNS + cs * CS_RUNS;
            double fieldingRuns = errors * ERROR_RUNS;

            double war = (battingRuns + replacementRuns + baserunningRuns +fieldingRuns) / RUNS_PER_WIN;
            return war;
        }
        
        //pitcher contracts
        static double pitcherWar(double k, double bb, double hbp, double hr, double ip) {
            double fip = ( ( (13 * hr) + (3 * (bb + hbp)) - (2 * k) ) / ip ) + FIP_CONSTANT;
            double runsPer9 = LEAGUE_FIP - fip;
            double winsPer9 =  runsPer9 / RUNS_PER_WIN + REPLACEMENT_WINS_PER_9;
            double war = winsPer9 * (ip / 9.0);
            return war;
        }
    
        //main 
        public static void main(String[] args) {
        
        System.out.print("Enter Player Age: ");
        int age = keyboard.nextInt();

        System.out.print("Hitter or Pitcher? (h/p): ");
        String type = keyboard.next();

        double war = 0;
        double total = 0;

        if (type.equalsIgnoreCase("h")){
            //hitter stats
            System.out.print("Enter wRC+: ");
            double wrcPlus = keyboard.nextDouble();

            System.out.print("Enter Plate Appearances: ");
            double pa = keyboard.nextDouble();

            System.out.print("Enter Stolen Bases: ");
            double sb = keyboard.nextDouble();

            System.out.print("Enter Caught Stealing: ");
            double cs = keyboard.nextDouble();

            System.out.print("Enter Errors: ");
            double errors = keyboard.nextDouble();

            war = hitterWar(wrcPlus, pa, sb, cs, errors);
        }
            else if(type.equalsIgnoreCase("p")){
            //pitcher stats
            System.out.print("Enter Strikeouts: ");
            double k = keyboard.nextDouble();

            System.out.print("Enter Walks: ");
            double bb = keyboard.nextDouble();

            System.out.print("Enter Hit By Pitches: ");
            double hbp = keyboard.nextDouble();

            System.out.print("Enter Home Runs: ");
            double hr = keyboard.nextDouble();

            System.out.print("Enter Innings Pitched: ");
            double ip = keyboard.nextDouble();

            war = pitcherWar(k, bb, hbp, hr, ip);
            }
                else {
                    System.out.print("Invalid Input ");
                    return;
                }

        System.out.printf("Estimated WAR: %.2f%n", war);

        
        //contract code
        System.out.print("How many years is the contract: ");
        int years = keyboard.nextInt();

        //decline after 30
        double inflationMultiplier = 1.0;
        
        for (int year = 1; year <= years; year++) {
        int ageThatYear = age + year;
        int yearsOfDecline =  ageThatYear - Math.max(age, DECLINE_START_AGE);
        if (yearsOfDecline < 0) {
            yearsOfDecline = 0;
        }
        double warLost = yearsOfDecline * DECLINE_PER_YEAR;
        double projectedWar = war - warLost;

        //inflation
        if(year > 1) {
            inflationMultiplier = inflationMultiplier * (1 +MARKET_INFLATION);
        }
    
        //salary
        double value = DOLLARS_PER_WAR * projectedWar * inflationMultiplier;
        if (value < MIN_SALARY) {
            value = MIN_SALARY;
        }

        total = total + value;

        System.out.printf("Year %d, Age %d, Projected WAR %.1f, Value $%.2fM%n", year, ageThatYear, projectedWar, value);
        }

        System.out.println("----------------------");
        System.out.printf("Contract: %d years, $%.2fM total, $%.2fM per year%n", years, total, total / years);
    }    
}

