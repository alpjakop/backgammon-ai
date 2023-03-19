package reinforcementlearning;

import backgammon.Board;
import backgammon.Game;

public class NeuralNetwork {
    public double[] entryVector(Board board, Game game) {
        // Create a new array of length 445 to store the feature vector
        double[] featureVector = new double[445]; // 9*2*24 + 6*2 + 1 (turn (0 for white and 1 for black)) = 445

        // Get the current state of the game board
        int[] points = board.getPoints(); // positions of stones
        int[] bar = board.getBar(); // number stones on the bar
        int turn = game.getTurn(); // white turn = 0, black turn = 1

        // Check that the points array and the bar array is the expected length
        if (points.length != 432) {
            throw new IllegalArgumentException("Invalid points array length: " + points.length);
        }

        if (bar.length != 12) {
            throw new IllegalArgumentException("Invalid bar array length: " + bar.length);
        }

        // Loop through each position on the board (i.e., each point) and encode the position of each stone as a feature
        for (int i = 0; i < 432; i++) {
            featureVector[i] = points[i];
        }

        // Loop through each stone on the bar
        for (int i=432; i<444; i++) {
            featureVector[i] = bar[i-432];
        }

        // Add the turn to the feature vector
        featureVector[444] = turn;

        // Return the final feature vector
        return featureVector;
    }
}