package backgammon;

import reinforcementlearning.NeuralNetwork;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Game game = new Game();
        Scanner scanner = new Scanner(System.in);

        while (!game.isEnded()) {
            BoardDrawerCL.draw(game.getBoard());
            game.roll();
            ShowOnlyDices dices = game.getDice();
            System.out.println("Dice 1: " + dices.getDiceOne());
            System.out.println("Dice 2: " + dices.getDiceTwo());

            Stone.Color turn = game.getPlayer();
            System.out.println("It is " + turn.toString() + "'s turn.");

            while (game.dices.getDiceOneUses() != 0 || game.dices.getDiceTwoUses() != 0) {
                if (game.board.getBarCount(turn) == 0) {
                    System.out.println("Enter a move in the format 'from to'");
                    String input = scanner.nextLine();
                    try {
                        String[] parts = input.split(" ");
                        int from = Integer.parseInt(parts[0]);
                        int to = Integer.parseInt(parts[1]);
                        game.move(from-1, to); // -1 to match the visual representation with array index
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input");
                    } catch (WrongMoveException e) {
                        System.out.println(e.getMessage());
                    }
                }
                else {
                    System.out.println("Enter a move in the format 'position'");
                    String input = scanner.nextLine();
                    try {
                        int position = Integer.parseInt(input);
                        game.put(position);
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid input");
                    } catch (WrongMoveException e) {
                        System.out.println(e.getMessage());
                    }
                }
            }
        }
        scanner.close();
        System.out.println("Winner: " + game.winner());
    }
}
