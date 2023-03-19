package backgammon;

import backgammon.Stone.Color;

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
		default:	return false;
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
}
