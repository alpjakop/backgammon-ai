package backgammon;

import backgammon.Stone.Color;

import java.util.Arrays;
import java.util.HashSet;
import java.util.ArrayList;

public class Board {
	private int homeWhite;
	private int homeBlack;
	private int barWhite;
	private int barBlack;
	private int[] stoneCounts;
	private Stone.Color[] stoneColors;

	public Board(){
		init();
	}

	public void init(){
		homeWhite = 0;
		homeBlack = 0;
		barWhite = 0;
		barBlack = 0;
		stoneCounts = new int[24];
		stoneColors = new Stone.Color[24];
		for(int i=0; i<24; i++){
			stoneColors[i] = Stone.Color.NONE;
		}
		stoneCounts[0] = 2; stoneColors[0] = Stone.Color.WHITE;
		stoneCounts[11] = 5; stoneColors[11] = Stone.Color.WHITE;
		stoneCounts[16] = 3; stoneColors[16] = Stone.Color.WHITE;
		stoneCounts[18] = 5; stoneColors[18] = Stone.Color.WHITE;
		stoneCounts[23] = 2; stoneColors[23] = Stone.Color.BLACK;
		stoneCounts[12] = 5; stoneColors[12] = Stone.Color.BLACK;
		stoneCounts[7] = 3; stoneColors[7] = Stone.Color.BLACK;
		stoneCounts[5] = 5; stoneColors[5] = Stone.Color.BLACK;
	}

	public Stone.Color getStoneColor(int i) {
		if(i < 0 || i > 24) return Stone.Color.NONE;

		return stoneColors[i];
	}

	public int getStoneCount(int i) {
		if(i < 0 || i > 24) return 0;

		return stoneCounts[i];
	}

	public Stone getStone(int i) {
		if(i < 0 || i > 24) return Stone.NONE;

		switch(stoneColors[i]){
			case WHITE: return Stone.WHITE;
			case BLACK: return Stone.BLACK;
			default: return Stone.NONE;
		}
	}

	public int getBarCount(Color color) {
		switch(color){
			case WHITE: return barWhite;
			case BLACK: return barBlack;
			default: return 0;
		}
	}

	public boolean canMove(int from, int count){
		if(from < 0 || from > 24) return false;

		if(stoneCounts[from] == 0) return false;
		Stone.Color who = stoneColors[from];
		int target;
		if(who == Stone.Color.WHITE){
			if(barWhite > 0) return false;
			target = from + count;
		}else{
			if(barBlack > 0) return false;
			target = from - count;
		}
		if(target > 23 || target < 0){
			return hasAllInBase(who,from);
		}
		Stone.Color tarwho = stoneColors[target];
		if(tarwho == who || tarwho == Stone.Color.NONE){
			return true;
		}else{
			return stoneCounts[target] == 1;
		}
	}

	public boolean canPut(Stone.Color color, int number){
		switch(color){
			case WHITE:
				if(barWhite == 0) return false;
				if(stoneColors[number-1] == Stone.Color.BLACK) return false;
				break;
			case BLACK:
				if(barBlack == 0) return false;
				if(stoneColors[24-number] == Stone.Color.WHITE) return false;
				break;
			default:
				return false;
		}
		return true;
	}

	public boolean hasAllInBase(Stone.Color color, int except){
		int f;
		int t;
		switch(color){
			case WHITE:
				if(barWhite > 0) return false;
				f=0; t=18;
				break;
			case BLACK:
				if(barBlack > 0) return false;
				f=6; t=24;
				break;
			default: return false;
		}

		for(int i=f; i < t; i++){
			if(stoneColors[i] == color && (i != except || stoneCounts[i] > 1)){
				return false;
			}
		}

		return true;
	}

	public void move(int from, int count) throws WrongMoveException{
		if(!canMove(from,count)) throw new WrongMoveException();
		if(stoneColors[from] == Stone.Color.WHITE){
			int target = from + count;
			if(target > 23){
				homeWhite++;
			}else if(stoneColors[target] == Stone.Color.BLACK){
				removeStone(target);
				barBlack++;
				addStone(target,Stone.Color.WHITE);
			}else{
				addStone(target,Stone.Color.WHITE);
			}
		}else{
			int target = from - count;
			if(target < 0){
				homeBlack++;
			}else if(stoneColors[target] == Stone.Color.WHITE){
				removeStone(target);
				barWhite++;
				addStone(target,Stone.Color.BLACK);
			}else{
				addStone(target,Stone.Color.BLACK);
			}
		}
		removeStone(from);
	}

	public void put(Stone.Color color, int number) throws WrongMoveException{
		if(!canPut(color,number)) throw new WrongMoveException();

		switch(color){
			case WHITE:
				barWhite--;
				addStone(number-1,color);
				break;
			case BLACK:
				barBlack--;
				addStone(24-number,color);
				break;
		}
	}

	private void removeStone(int from) {
		if(stoneCounts[from] <= 0)
			throw new IllegalArgumentException("Removing stone from zero at " + from);
		stoneCounts[from]--;
		if(stoneCounts[from] == 0){
			stoneColors[from] = Stone.Color.NONE;
		}
	}

	private void addStone(int to, Stone.Color color) {
		if(stoneColors[to] != Stone.Color.NONE && stoneColors[to] != color)
			throw new IllegalArgumentException("Adding wrong color of stone to " + to);
		stoneCounts[to]++;
		if(stoneColors[to] == Stone.Color.NONE){
			stoneColors[to] = color;
		}
	}

	public int getHome(Color color) {
		switch(color){
			case WHITE: return homeWhite;
			case BLACK: return homeBlack;
			default: return 0;
		}
	}

	public int[] getPoints() {
		// loop of 9 case white + 9 case black
		// ex: for 1st case on our board at init, we have two white so 2nd case of points is set to 1
		int[] points = new int[432];
		for (int i=0; i<24; i++) {
			if (getStoneCount(i) != 0) {
				if (stoneColors[i] == Color.WHITE){
					points[i*9*2 + (getStoneCount(i) - 1)] = 1;
				}
				else {
					points[i*9*2+9 + (getStoneCount(i) - 1)] = 1;
				}
			}
		}
		return points;
	}

	public int[] getBar() {
		int[] bar = new int[12];
		if (getBarCount(Color.WHITE) != 0) {
			bar[getBarCount(Color.WHITE) - 1] = 1;
		}
		if (getBarCount(Color.BLACK) != 0) {
			bar[6 + getBarCount(Color.BLACK) - 1] = 1;
		}
		return bar;
	}
	/*
    zarlarin ayni gelme durumu - farkli gelme durumu
    butun hamleleri kirik taslara oynama
    kirik tas + normal hamle oynama
    kirik tas olmama durumu
    zarlari butun olasiliklariyla (farkli siralamalarla) deneme
    SADECE BUTUN ZARLAR OYNANDIKTAN SONRAKI DURUMU LISTEYE EKLE
     */

	private class Move {
		public String type;	// move or put
		public int from;
		public int to;
		public int position;

		public Move(String type, int from, int to) {	// constructor for "move"
			this.type = type;
			this.from = from;
			this.to = to;
		}

		public Move(String type, int position) {		// constructor for "put"
			this.type = type;
			this.position = position;
		}
	}
/*
	public ArrayList<Move[]> possibleMoves(Stone.Color player, int diceOne, int diceTwo) {
		HashSet<Move[]> moves = new HashSet<>();
		ArrayList<Integer> dicesRemaining;

		if (diceOne == diceTwo) {
			dicesRemaining = new ArrayList<>(Arrays.asList(diceOne, diceOne, diceOne, diceOne));
		} else{
			dicesRemaining = new ArrayList<>(Arrays.asList(diceOne, diceTwo));
		}

		for () {	// can't find what to write inside but the idea is to add all the possibilities until no new move combination is left
			Move[] move = new Move[dicesRemaining.size()];
			/*
			if (getBarCount(player) = 0)						only move
			if (getBarCount(player) = 1)						put + move
			if (getBarCount(player) = 2 && diceOne == diceTwo)	put + move
			if (getBarCount(player) = 2 && diceOne != diceTwo)	put
			if (getBarCount(player) = 3 && diceOne == diceTwo)	put + move
			if (getBarCount(player) = 3 && diceOne != diceTwo)	put
			if (getBarCount(player) > 3)						only put

				and then the while written down inside each of these if
			*//*
			while (!dicesRemaining.isEmpty()) {
				if (getBarCount(player) > 0) {
					for (int i : dicesRemaining) {
						if (canPut(player, i)) {
							move[dicesRemaining.size() - 1] = new Move("put", i);
							dicesRemaining.remove(i);
						}
					}
				}
				else {
					for (int j=0; j<24; j++) {
						if (getStoneColor(j) == player) {
							for (int k : dicesRemaining) {
								if (canMove(j, k)) {
									move[dicesRemaining.size() - 1] = new Move("move", j, k);
									dicesRemaining.remove(k);
								}
							}
						}
					}
				}
			}
			moves.add(move);
		}
		return new ArrayList<>(moves);
	}*/

	public ArrayList<Board> possibleBoards(Stone.Color player, int diceOne, int diceTwo) throws WrongMoveException {
		HashSet<Board> boards = new HashSet<>();
		ArrayList<Integer> moves;

		if (diceOne == diceTwo) {
			moves = new ArrayList<>(Arrays.asList(diceOne, diceOne, diceOne, diceOne));
		} else{
			moves = new ArrayList<>(Arrays.asList(diceOne, diceTwo));
		}

		Board newBoard = this;
		while (!moves.isEmpty()) {
			if (getBarCount(player) > 0) {
				for (int i : moves) {
					if (canPut(player, i)) {
						newBoard.put(player, i);
						moves.remove(i);
					}
				}
			}
			else {
				for (int j=0; j<24; j++) {
					if (getStoneColor(j) == player) {
						for (int k : moves) {
							if (canMove(j, k)) {
								newBoard.move(j, k);
								moves.remove(k);
							}
						}
					}
				}
			}
		}
		boards.add(newBoard);
		return new ArrayList<>(boards);
	}
}
