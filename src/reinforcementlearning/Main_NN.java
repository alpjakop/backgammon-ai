package reinforcementlearning;

import backgammon.*;

// eldeki zarlar ve guncel tahta ile mumkun olan butun hamleleri bir tabloya toplayan bir metod
// game.roll() ve double[] entryVector = network.entryVector(game.getBoard(), game) yaptiktan sonra
// network yukarida bahsettigim tablodaki hamleleri test edicek, en yuksek degerli olani oynayacak
// (beyaz koyarsam sonuc siyah pozisyonuna verilecegi icin en dusuk degeri secicem, bunun tersi siyah icin gecerli)
// butun oynanan hamleler'in boardlari 2 farkli tabloda toplanacak (siyah hamleleri ve beyaz hamleleri)
// beyaz kazanirsa beyazlara +1 siyahlara -1 ile guncelleme, tersi icin de +1 -1 ler yer degistiriyor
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
                for (int i=0; i<game.getBoard().possibleBoards(turn, dice1, dice2).size(); i++) {
                    double[] entryVector = network.entryVector(game.getBoard().possibleBoards(turn, dice1, dice2).get(i), game);
                    // vectoru network'e yukle
                }
            } catch (WrongMoveException e) {

            }
        }
    }
}