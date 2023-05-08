package reinforcementlearning;

import backgammon.*;

// eldeki zarlar ve guncel tahta ile mumkun olan butun hamleleri bir tabloya toplayan bir metod
// game.roll() ve double[] entryVector = network.entryVector(game.getBoard(), game) yaptiktan sonra
// network yukarida bahsettigim tablodaki hamleleri test edicek, en yuksek degerli olani oynayacak
// (beyaz koyarsam sonuc siyah pozisyonuna verilecegi icin en dusuk degeri secicem, bunun tersi siyah icin gecerli)
// butun oynanan hamleler'in boardlari 2 farkli tabloda toplanacak (siyah hamleleri ve beyaz hamleleri)
// beyaz kazanirsa beyazlara +1 siyahlara -1 ile guncelleme, tersi icin de +1 -1 ler yer degistiriyor

// a method that collects all possible moves into a table with the dice in hand and the current board
// after game.roll() and double[] entryVector = network.entryVector(game.getBoard(), game)
// the network will test the moves in the table I mentioned above and play the one with the highest value
// (if I put white I will choose the lowest value because the result will be given to the black position, and vice versa for black)
// the boards of all played moves will be collected in 2 different tables (black moves and white moves)
// update with +1 to whites and -1 to blacks if white wins, and vice versa, +1 -1s swap places
public class Main_NN {
    public static void main(String[] args) {
        Game game = new Game();
        NeuralNetwork network = new NeuralNetwork();

        while (!game.isEnded()) {
            game.roll();
            int dice1 = game.getDice().getDiceOne();
            int dice2 = game.getDice().getDiceTwo();
            Stone.Color turn = game.getPlayer();

            try {
                double probabiliteMax = -1;
                int i_deBoardMax=0;
                for (int i=0; i<game.getBoard().possibleBoards(turn, dice1, dice2).size(); i++) {
                    double[] entryVector = network.entryVector(game.getBoard().possibleBoards(turn, dice1, dice2).get(i), game);
                    // vectoru network'e yukle
                    double probabiliteCurr = network.predict(entryVector);
                    if(probabiliteMax<probabiliteCurr){
                        probabiliteMax=probabiliteCurr;
                        i_deBoardMax=i;
                    }
                }

            } catch (WrongMoveException e) {

            }
        }
    }
}