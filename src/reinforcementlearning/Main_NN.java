package reinforcementlearning;

import backgammon.*;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.factory.Nd4j;
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

// a method that collects all possible moves into a table with the dice in hand and the current board
// after game.roll() and double[] entryVector = network.entryVector(game.getBoard(), game)
// the network will test the moves in the table I mentioned above and play the one with the highest value
// (if I put white I will choose the lowest value because the result will be given to the black position, and vice versa for black)
// the boards of all played moves will be collected in 2 different tables (black moves and white moves)
// update with +1 to whites and -1 to blacks if white wins, and vice versa, +1 -1s swap places
public class Main_NN {

        public HashMap<INDArray,INDArray> generateGame(NeuralNetwork proGammon){
        Game game = new Game();
        HashMap<INDArray, INDArray> movesMadeByWhite = new HashMap<>();
        HashMap<INDArray, INDArray> movesMadeByBlack = new HashMap<>();
        HashMap<INDArray, INDArray> movesMadeByBoth = new HashMap<>();




        while (!game.isEnded()) {
            game.roll();
            int dice1 = game.getDice().getDiceOne();
            int dice2 = game.getDice().getDiceTwo();
            Stone.Color turn = game.getPlayer();
            ArrayList<Board.Move[]> possibleMoves = game.getBoard().possibleMoves(turn, dice1, dice2);
            // Si le joueur ne peut pas bouger on reboucle
            if (!possibleMoves.isEmpty()) {
                try {
                    double proba_meilleur_move = -1;
                    int rangDuBoardApresMeilleurMove = 0;
                    double[] entryVectorMax = {};

                    // On parcours les boards possibles pour trouver le board avec la meilleure proba de victoire
                    for (int i = 0; i < game.getBoard().possibleBoards(turn, possibleMoves).size(); i++) {
                        double[] entryVector = proGammon.entryVector(game.getBoard().possibleBoards(turn, possibleMoves).get(i), game);
                        // vectoru network'e yukle
                        double temp = proGammon.predictDouble(entryVector);
                        if (proba_meilleur_move < temp) {
                            proba_meilleur_move = temp;
                            rangDuBoardApresMeilleurMove = i;
                            entryVectorMax = entryVector;
                        }
                    }

                    // Recupere le rang et le board du meilleur move et joue ce move
                    Board.Move[] bestMove = possibleMoves.get(rangDuBoardApresMeilleurMove);
                    for (int j = 1; j < bestMove.length; j++) {

                        if (bestMove[j].getType().equals("put")) {
                            game.put(bestMove[j].getPosition());
                        }
                        if (bestMove[j].getType().equals("move")) {
                            game.move(bestMove[j].getFrom(), bestMove[j].getTo());
                        }
                    }
                    // On enregistre le meilleur move dans des INDArray pour pouvoir creer un dataset d'entrainement
                    INDArray input = Nd4j.create(entryVectorMax).reshape(1, entryVectorMax.length);
                    //On l'ajoute au bon hashmap en fonction de qui a joue ce move
                    if (turn == Stone.Color.WHITE) {
                        movesMadeByWhite.put(input, null);
                    }
                    if (turn == Stone.Color.BLACK) {
                        movesMadeByBlack.put(input, null);
                    }

                } catch (WrongMoveException e) {

                }
            }

        }

        //This code checks if the winner is white and sets the probabilities of white's moves to 1
        //and black's moves to 0. If the winner is black,
        // it sets the probabilities of white's moves to 0 and black's moves to 1.

        if (game.winner() == Stone.Color.WHITE) {
            for (Map.Entry<INDArray, INDArray> entry : movesMadeByWhite.entrySet()) {
                INDArray output = Nd4j.onesLike(entry.getValue());
                entry.setValue(output);
            }
            for (Map.Entry<INDArray, INDArray> entry : movesMadeByBlack.entrySet()) {
                INDArray output = Nd4j.zerosLike(entry.getValue());
                entry.setValue(output);
            }
        } else if (game.winner() == Stone.Color.BLACK) {
            for (Map.Entry<INDArray, INDArray> entry : movesMadeByWhite.entrySet()) {
                INDArray output = Nd4j.zerosLike(entry.getValue());
                entry.setValue(output);
            }
            for (Map.Entry<INDArray, INDArray> entry : movesMadeByBlack.entrySet()) {
                INDArray output = Nd4j.onesLike(entry.getValue());
                entry.setValue(output);
            }
        }
        //On met les resultats dans le Hashmap final
        movesMadeByBoth.putAll(movesMadeByBlack);
        movesMadeByBoth.putAll(movesMadeByWhite);

        return  movesMadeByBoth;
    }



    public static void main(String[] args) {
        Main_NN main = new Main_NN();
        NeuralNetwork proGammon = new NeuralNetwork();
        proGammon.trainData(main.generateGame(proGammon));
    }
}