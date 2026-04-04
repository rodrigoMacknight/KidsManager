package com.mygdx.kidsmanager.service;

import com.mygdx.kidsmanager.Screen.PlayScreen;
import com.mygdx.kidsmanager.domain.EventChoice;
import com.mygdx.kidsmanager.domain.GameEvent;
import com.mygdx.kidsmanager.domain.Kid;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ElonEvents {

    private static final Random rng = new Random();

    public static List<GameEvent> buildPool() {
        List<GameEvent> pool = new ArrayList<>();
        pool.addAll(elonEvents());
        pool.addAll(globalEvents());
        return pool;
    }

    private static List<GameEvent> elonEvents() {
        List<GameEvent> e = new ArrayList<>();

        e.add(new GameEvent(
            "The Salute",
            "Elon does a Roman salute at the inauguration.\n" +
            "Advertisers are fleeing X in droves.\n" +
            "The kids caught it on TV.",
            new EventChoice("Distract them with cartoons  [-$1,000 budget]",
                "Nazi Salute: distracted kids. Lost $1,000 budget.",
                () -> PlayScreen.player.kidsBalance -= 1000),
            new EventChoice("Let them process it  [all kids -15 happiness, -$2,000 budget]",
                "Nazi Salute: kids witnessed it. All -15 happiness, lost $2,000 budget.",
                () -> {
                    for (Kid k : PlayScreen.kids) k.happiness = Math.max(0, k.happiness - 15);
                    PlayScreen.player.kidsBalance -= 2000;
                })
        ));

        e.add(new GameEvent(
            "Epstein Files",
            "Elon's name surfaces in newly released\n" +
            "Epstein documents. The press is hungry.\n" +
            "Legal fees are incoming.",
            new EventChoice("Hire a PR firm  [-$3,000 savings]",
                "Epstein Files: hired PR firm. Lost $3,000 savings.",
                () -> PlayScreen.player.balance -= 3000),
            new EventChoice("Say nothing and lay low  [-$1,000 savings, kids -10 happiness]",
                "Epstein Files: stayed quiet. Lost $1,000 savings, kids -10 happiness.",
                () -> {
                    PlayScreen.player.balance -= 1000;
                    for (Kid k : PlayScreen.kids) k.happiness = Math.max(0, k.happiness - 10);
                })
        ));

        e.add(new GameEvent(
            "Twitter Acquisition",
            "Elon acquires Twitter for $44 billion.\n" +
            "Tesla stock tanks. X stock doesn't exist.\n" +
            "Your investment portfolio is confused.",
            new EventChoice("Buy X stock (gamble)  [50/50: +$5,000 or -$3,000]",
                "Twitter deal: gambled on X stock.",
                () -> {
                    if (rng.nextBoolean()) PlayScreen.player.balance += 5000;
                    else PlayScreen.player.balance -= 3000;
                }),
            new EventChoice("Play it safe  [-$1,500 budget, inflation]",
                "Twitter deal: played safe. Lost $1,500 budget to inflation.",
                () -> PlayScreen.player.kidsBalance -= 1500)
        ));

        e.add(new GameEvent(
            "Starlink Mega Contract",
            "SpaceX signs a $10B government contract.\n" +
            "Stocks surge. Elon sends you a text:\n" +
            "\"Good times. Enjoy it while it lasts.\"",
            new EventChoice("Cash your bonus  [+$5,000 savings]",
                "Starlink contract: cashed bonus. +$5,000 savings.",
                () -> PlayScreen.player.balance += 5000),
            new EventChoice("Reinvest in the kids  [+$3,000 budget]",
                "Starlink contract: reinvested in kids. +$3,000 budget.",
                () -> PlayScreen.player.kidsBalance += 3000)
        ));

        e.add(new GameEvent(
            "DOGE Appointment",
            "Elon is appointed to lead the Department\n" +
            "of Government Efficiency. New childcare\n" +
            "compliance costs are announced.",
            new EventChoice("Absorb the costs  [-$1,500 budget]",
                "DOGE: absorbed compliance costs. Lost $1,500 budget.",
                () -> PlayScreen.player.kidsBalance -= 1500),
            new EventChoice("Cut corners on hygiene  [all kids -20 hygiene]",
                "DOGE: cut hygiene corners. All kids -20 hygiene.",
                () -> {
                    for (Kid k : PlayScreen.kids) k.higiene = Math.max(0, k.higiene - 20);
                })
        ));

        e.add(new GameEvent(
            "Cybertruck Recall #7",
            "Cybertruck recall announced. The wipers\n" +
            "apparently are optional. Tesla PR is in\n" +
            "crisis mode. Markets dip.",
            new EventChoice("Short Tesla  [+$3,000 savings]",
                "Cybertruck recall: shorted Tesla. +$3,000 savings.",
                () -> PlayScreen.player.balance += 3000),
            new EventChoice("Buy the dip  [50/50: +$4,000 or -$2,000]",
                "Cybertruck recall: bought the dip.",
                () -> {
                    if (rng.nextBoolean()) PlayScreen.player.balance += 4000;
                    else PlayScreen.player.balance -= 2000;
                })
        ));

        e.add(new GameEvent(
            "Grimes Custody Battle",
            "Elon and Grimes are in a public custody\n" +
            "battle over X AE A-12. The kids overhear\n" +
            "your phone call about it.",
            new EventChoice("Talk to the kids about it  [-10 happiness, +5 mental health all]",
                "Grimes custody: talked it through. All kids -10 happiness, +5 mental health.",
                () -> {
                    for (Kid k : PlayScreen.kids) {
                        k.happiness    = Math.max(0,   k.happiness    - 10);
                        k.mentalHealth = Math.min(100, k.mentalHealth +  5);
                    }
                }),
            new EventChoice("Pretend nothing happened  [all kids -20 happiness]",
                "Grimes custody: ignored it. All kids -20 happiness.",
                () -> {
                    for (Kid k : PlayScreen.kids) k.happiness = Math.max(0, k.happiness - 20);
                })
        ));

        e.add(new GameEvent(
            "Mars Colony Announcement",
            "Elon announces humans will live on Mars\n" +
            "by 2026. The stock surges. The kids ask\n" +
            "if they're going.",
            new EventChoice("Sell everything now  [+$6,000 savings]",
                "Mars announcement: sold everything. +$6,000 savings.",
                () -> PlayScreen.player.balance += 6000),
            new EventChoice("Hold steady  [+$2,000 savings]",
                "Mars announcement: held steady. +$2,000 savings.",
                () -> PlayScreen.player.balance += 2000)
        ));

        e.add(new GameEvent(
            "Joe Rogan Appearance",
            "Elon smokes weed live on Joe Rogan.\n" +
            "Tesla dips 8%. The memes are incredible.\n" +
            "The kids think it's hilarious.",
            new EventChoice("Short Tesla while you can  [+$3,000 savings]",
                "Joe Rogan: shorted Tesla. +$3,000 savings.",
                () -> PlayScreen.player.balance += 3000),
            new EventChoice("All kids watch the clip  [all kids +15 happiness]",
                "Joe Rogan: kids watched the clip. All +15 happiness.",
                () -> {
                    for (Kid k : PlayScreen.kids) k.happiness = Math.min(100, k.happiness + 15);
                })
        ));

        e.add(new GameEvent(
            "Neuralink FDA Approval",
            "The FDA approves Neuralink. Elon tweets:\n" +
            "\"Children should be first adopters.\"\n" +
            "The parents are calling you.",
            new EventChoice("Sign the waiver  [all kids +10 intelligence, -10 mental health]",
                "Neuralink: signed the waiver. All kids +10 intelligence, -10 mental health.",
                () -> {
                    for (Kid k : PlayScreen.kids) {
                        k.intelligence = Math.min(100, k.intelligence + 10);
                        k.mentalHealth = Math.max(0,   k.mentalHealth - 10);
                    }
                }),
            new EventChoice("Absolutely not  [+$1,000 budget, parents approve]",
                "Neuralink: refused. +$1,000 budget.",
                () -> PlayScreen.player.kidsBalance += 1000)
        ));

        return e;
    }

    private static List<GameEvent> globalEvents() {
        List<GameEvent> e = new ArrayList<>();

        e.add(new GameEvent(
            "Stock Market Crash",
            "Markets are in freefall. Your investment\n" +
            "portfolio is having a bad day.\n" +
            "The news is on in the nursery.",
            new EventChoice("Panic sell  [-$4,000 savings]",
                "Market crash: panic sold. Lost $4,000 savings.",
                () -> PlayScreen.player.balance -= 4000),
            new EventChoice("Hold and pray  [-$2,000 savings]",
                "Market crash: held. Lost $2,000 savings.",
                () -> PlayScreen.player.balance -= 2000)
        ));

        e.add(new GameEvent(
            "Bull Market",
            "Everything is going up. Your savings\n" +
            "account is looking healthy.\n" +
            "The kids don't care.",
            new EventChoice("Take the gains  [+$4,000 savings]",
                "Bull market: took gains. +$4,000 savings.",
                () -> PlayScreen.player.balance += 4000),
            new EventChoice("Let it ride  [+$2,000 savings]",
                "Bull market: let it ride. +$2,000 savings.",
                () -> PlayScreen.player.balance += 2000)
        ));

        e.add(new GameEvent(
            "Tax Audit",
            "The IRS is auditing the household.\n" +
            "Someone reported unusual deductions.\n" +
            "Lawyers are expensive.",
            new EventChoice("Pay up quietly  [-$3,000 savings]",
                "Tax audit: paid quietly. Lost $3,000 savings.",
                () -> PlayScreen.player.balance -= 3000),
            new EventChoice("Fight it  [50/50: free or -$5,000]",
                "Tax audit: fought it.",
                () -> {
                    if (!rng.nextBoolean()) PlayScreen.player.balance -= 5000;
                })
        ));

        e.add(new GameEvent(
            "Health Inspector Visit",
            "A health inspector shows up unannounced.\n" +
            "They check the nursery. The report\n" +
            "will go to the parents.",
            new EventChoice("Bribe them  [-$500 budget, all kids hygiene 100]",
                "Health inspector: bribed them. Lost $500 budget, all kids hygiene set to 100.",
                () -> {
                    PlayScreen.player.kidsBalance -= 500;
                    for (Kid k : PlayScreen.kids) k.higiene = 100;
                }),
            new EventChoice("Take the violation  [-$1,500 budget, all kids -20 hygiene]",
                "Health inspector: took the violation. Lost $1,500 budget, all kids -20 hygiene.",
                () -> {
                    PlayScreen.player.kidsBalance -= 1500;
                    for (Kid k : PlayScreen.kids) k.higiene = Math.max(0, k.higiene - 20);
                })
        ));

        e.add(new GameEvent(
            "Viral Social Post",
            "A video of the kids playing went viral.\n" +
            "The parents are thrilled. Donations and\n" +
            "sponsorships are flooding in.",
            new EventChoice("Accept the sponsorship  [+$3,000 budget]",
                "Viral post: accepted sponsorship. +$3,000 budget.",
                () -> PlayScreen.player.kidsBalance += 3000),
            new EventChoice("Keep the cash yourself  [+$2,000 savings]",
                "Viral post: kept the cash. +$2,000 savings.",
                () -> PlayScreen.player.balance += 2000)
        ));

        e.add(new GameEvent(
            "Whiskey Cabinet Incident",
            "A kid found the whiskey cabinet.\n" +
            "It's unclear how much was consumed.\n" +
            "They seem... very happy.",
            new EventChoice("Let it slide  [random kid +40 happiness, -30 health]",
                "Whiskey cabinet: let it slide. Random kid +40 happiness, -30 health.",
                () -> {
                    if (!PlayScreen.kids.isEmpty()) {
                        Kid k = PlayScreen.kids.get(rng.nextInt(PlayScreen.kids.size()));
                        k.happiness = Math.min(100, k.happiness + 40);
                        k.health    = Math.max(0,   k.health    - 30);
                    }
                }),
            new EventChoice("Confiscate it  [random kid -20 happiness]",
                "Whiskey cabinet: confiscated. Random kid -20 happiness.",
                () -> {
                    if (!PlayScreen.kids.isEmpty()) {
                        Kid k = PlayScreen.kids.get(rng.nextInt(PlayScreen.kids.size()));
                        k.happiness = Math.max(0, k.happiness - 20);
                    }
                })
        ));

        e.add(new GameEvent(
            "Paparazzi Offer",
            "A tabloid photographer is offering\n" +
            "$3,000 for candid nursery photos.\n" +
            "The kids are photogenic today.",
            new EventChoice("Accept  [+$3,000 savings, random kid -15 happiness]",
                "Paparazzi: accepted. +$3,000 savings, random kid -15 happiness.",
                () -> {
                    PlayScreen.player.balance += 3000;
                    if (!PlayScreen.kids.isEmpty()) {
                        Kid k = PlayScreen.kids.get(rng.nextInt(PlayScreen.kids.size()));
                        k.happiness = Math.max(0, k.happiness - 15);
                    }
                }),
            new EventChoice("Refuse  [nothing]",
                null,
                () -> { })
        ));

        e.add(new GameEvent(
            "Intern Nanny Offer",
            "A nanny agency is offering a free intern\n" +
            "for 30 in-game days. Low skill,\n" +
            "but free is free.",
            new EventChoice("Accept  [+$2,000 budget bonus]",
                "Intern nanny: accepted. +$2,000 budget.",
                () -> PlayScreen.player.kidsBalance += 2000),
            new EventChoice("Decline  [nothing]",
                null,
                () -> { })
        ));

        return e;
    }
}
