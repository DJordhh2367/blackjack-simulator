//gains and losses are tracked and if invalid value, you are prompted to reenter wager
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scan = new Scanner(System.in);

        String[] allCards = {"AC", "AH", "AS", "AD", "2C", "2H", "2S", "2D", "3C", "3H", "3S", "3D", "4C", "4H", "4S", "4D", "5C", "5H", "5S", "5D", "6C", "6H", "6S", "6D", "7C", "7H", "7S", "7D", "8C", "8H", "8S", "8D", "9C", "9H", "9S", "9D", "10C", "10H", "10S", "10D", "JC", "JH", "JS", "JD", "QC", "QH", "QS", "QD", "KC", "KH", "KS", "KD"};
        ArrayList<String> cards = new ArrayList<>();
        for (String card : allCards) {
            cards.add(card);
        }

        System.out.println("Do you want to play a game of Blackjack? (y = yes, n = no)");
        String play = scan.nextLine();
        double cash = 20;

        while (play.equalsIgnoreCase("y") && (cash > 0)) {
            System.out.println("You are starting off with $" + cash + ". How much would you like to bet?");
            double wager = getValidWager(scan, cash);

            ArrayList<String> playerCards = new ArrayList<>();
            playerCards.add(drawCard(cards));
            playerCards.add(drawCard(cards));

            ArrayList<String> dealerCards = new ArrayList<>();
            dealerCards.add(drawCard(cards));
            dealerCards.add(drawCard(cards));

            System.out.println("Your cards are " + playerCards + " and the dealer's visible card is " + dealerCards.get(0));

            // checks for a lucky player black jack
            if (getTotal(playerCards) == 21 && getTotal(dealerCards) != 21) {
                System.out.println("Congratulations! You got a Blackjack!");
                cash = determineWinner(playerCards, dealerCards, wager, cash);
                System.out.println("You win! You have $" + cash + ". Play again? (y/n)");
            }
           else {
                while (true) {
                    System.out.println("Would you like to hit or stand? (h = hit, s = stand)");
                    String decision = scan.next();
                    if (decision.equalsIgnoreCase("h")) {
                        playerCards.add(drawCard(cards));
                        System.out.println("Your cards are " + playerCards);
                        if (getTotal(playerCards) > 21) {
                            cash = determineWinner(playerCards, dealerCards, wager, cash);
                            System.out.println("You busted. You have $" + cash + ".");
                            if (cash <= 0) {
                                System.out.println("Game over buddy. You're out of money. Better luck next time!");
                                return;
                            }
                            break;
                        }
                    } else if (decision.equalsIgnoreCase("s")) {
                        // Dealer's turn
                        while (getTotal(dealerCards) <= 16) {
                            dealerCards.add(drawCard(cards));
                        }
                        System.out.println("Dealer's cards are " + dealerCards);

                        // determines a winner and updates everything
                        cash = determineWinner(playerCards, dealerCards, wager, cash);
                        break;
                    }
                }
            }

            play = getValidChoice(scan, "Play again? (y/n)", "y", "n");
        }

        System.out.println("Thanks for playing!");
    }
//looking for an acceptable wager
    public static double getValidWager(Scanner scan, double cash) {
        while (true) {
            double wager;
            try {
                wager = Double.parseDouble(scan.next());
                if (wager > cash || wager <= 0) {
                    System.out.println("Invalid. Please enter an acceptable bet.");
                } else {
                    return wager;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid. Please enter an acceptable bet.");
            }
        }
    }
//checking for a valid choice
    public static String getValidChoice(Scanner scan, String prompt, String option1, String option2) {
        while (true) {
            System.out.println(prompt);
            String input = scan.next();
            if (input.equalsIgnoreCase(option1) || input.equalsIgnoreCase(option2)) {
                return input;
            } else {
               System.out.println("Invalid. Enter " + option1 + " or " + option2 + ".");
                          }
                      }
                  }
              //drawing cards from the deck
                  public static String drawCard(ArrayList<String> cards) {
                      int index = (int) (Math.random() * cards.size());
                      return cards.remove(index);
                  }
              //calculating random card values added together
                  public static int getTotal(ArrayList<String> cards) {
                      int total = 0;
                      int numOfAces = 0;

                      for (String card : cards) {
                          char rank = card.charAt(0);
                          if (rank == 'A') {
                              total += 11;
                              numOfAces++;
                          } else if (rank == 'K' || rank == 'Q' || rank == 'J'|| card.substring(0,2).equals("10")) {
                              total += 10;
                          } else {
                              total += Character.getNumericValue(rank);
                          }
                      }

                      while (total > 21 && numOfAces > 0) {
                          total -= 10;
                          numOfAces--;
                      }

                      return total;
                  }

                  // who wins how much does player win/lose
                  private static double determineWinner(ArrayList<String> playerCards, ArrayList<String> dealerCards, double wager, double cash) {
                      int playerTotal = getTotal(playerCards);
                      int dealerTotal = getTotal(dealerCards);
                    if (cash <= 0) {
                    System.out.println("Game over. Unlucky boss man. Try again!!");
                    }
                      // Check for Blackjack
                      if (playerTotal == 21 && playerCards.size() == 2) {
                          cash += 1.5 * wager;
                          System.out.println("You hit Blackjack NOWAYING! You have $" + cash);
                          return cash;
                      }

                      // Handle Aces for the dealer
                      while (dealerTotal > 21 && dealerCards.contains("AC")) {
                          dealerTotal -= 10;
                          dealerCards.remove("AC");
                      }

                      // Handle Aces for the player
                      while (playerTotal > 21 && playerCards.contains("AC")) {
                          playerTotal -= 10;
                          playerCards.remove("AC");
                      }

                      if (playerTotal == dealerTotal) {
                          System.out.println("Stalemate Nerdge. You have $" + cash);
                      } else if ((dealerTotal > 21 && playerTotal <= 21) || (playerTotal <= 21 && playerTotal > dealerTotal)) {
                          cash += wager;
                          System.out.println("You win! BRAVO! You have $" + cash);
                      } else if (playerTotal > 21 || (playerTotal < dealerTotal && dealerTotal <= 21)) {
                          cash -= wager;
                          System.out.println("FINITO. You have $" + cash);
                        if (cash <= 0) {
                        System.out.println("Game over. Unlucky boss man. Try again!!");
                        }
                      }
                      return cash;
                }
              }


