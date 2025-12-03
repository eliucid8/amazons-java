import java.util.ArrayList;
import java.util.Arrays;
public class Board extends AmazonsMain{
	private int[] board;
	private int[] white;
	private int[] black;
	
	public int cols;
	public int rows;
	
	/*
	 * -2 = off of board, -1 = arrow, 0 = empty, uppercase = white, lowercase = black.
	 *   a b
	 * c     d
	 * A     B
	 *   C D
	 * -11-10-9
	 * -1  0 +1
	 * +9+10+11
	 */
	
	//array of steps needed to traverse raw array
	public static int[] RAWDIR = new int[] {-13,-12,-11,-1,1,11,12,13};
	
	//assume board will be initialized as 10 x 10
	public Board(int cols, int rows) {
		board = new int[(cols + 2)*(rows + 2)];
		this.cols = cols;
		this.rows = rows;
		for(int i = 0; i < (cols + 2)*(rows + 2); i++) {
			if((i%(cols + 2) == 0) || (i%(cols+2) == (cols + 1)) || (i <= cols + 1) || (i >= (cols + 2) * (rows + 1))) {
				board[i] = -2;
			}
		}
		white = new int[4];
		black = new int[4];
		
		loadDefault();
	}
	
	//hardcoded start position
	public void loadDefault() {
		loadBoard("3a2a3/0/0/a8a/0/0/A8A/0/0/3A2A3");
	}
	
	public void printGame() {
		
		//create horizontal line string
		String hLine = "   +";
		
		print("   ");
		for(int i = 0; i < cols; i++) {
			print("  " + (char)('A' + i) + " ");
		}
		println();
		
		for(int i = 0; i < cols; i++) hLine += "---+";
		println(hLine);
		
		for(int i = 0; i < rows ; i++) {
			if(rows - i > 9) print(rows -i + " |");
			else print(" " + (rows - i) + " |");
			
			for(int j = 0; j < cols ; j++) {
				switch(getState(i * cols + j)) {
				case -1: print(" x |");
				break;
				case 1: print(" W |");
				break;
				case 2: print(" B |");
				break;
				
				case 'a': print(" a |");
				break;
				case 'b': print(" b |");
				break;
				case 'c': print(" c |");
				break;
				case 'd': print(" d |");
				break;
				
				case 'A': print(" A |");
				break;
				case 'B': print(" B |");
				break;
				case 'C': print(" C |");
				break;
				case 'D': print(" D |");
				break;
				
				default: print("   |");
				break;
				}
				
			}
			
			if(rows -i > 9) print(" " + (rows -i));
			else print(" " + (rows - i));
			
			println();
			println(hLine);
		}
		print("   ");
		for(int i = 0; i < cols; i++) {
			print("  " + (char)('A' + i) + " ");
		}
		println();
	}
	
	/**
	 * Returns a list of all spaces the piece could move to
	 * @param state array of the board we are checking the move on
	 * @param fen The "fen coordinate" of the space we are checking
	 * @return A list of all spaces the piece here could move to
	 */
	public ArrayList<Integer> findMove(int[] state, int fen) {
		ArrayList<Integer> out = new ArrayList<Integer>();
		
		//cur steps through the actual array's fen, which includes the off-limits areas.
		for(int step : RAWDIR) {
			//convert from fen board notation to raw array notation
			int cur = fenToArr(fen);
			
			//loop & a half, stepping in 1 direction until it's off of board or not on empty space.
			while(true) {
				cur += step;
				//print("Checking " + (cur) + "... ");
				if(state[cur] == 0) {
					out.add(cur);
					//println("Move Available");
				} else { 
					//println("Move not available, state " + board[cur % (cols + 2)][cur / (rows + 2)]);
					break;
				}
			}
			
			/*failed do while loop
			  do {
				//makes sure initial step (not moving at all) is added.
				print("Checking " + (cur - 11) + "... ");
				if(cur != fen + 11) {
					out.add(cur - 11);
					println("Move Available");
				} else println("Move not available");
				cur += step;
				println("Now checking " + (cur-11));
			}
			while(board[cur % (cols + 2)][cur / (rows + 2)] == 0);*/
			
			//original check for out of array. Moved to initialization of board.
			//(cur%(cols + 2) != 0) || (cur%(cols+2) != (cols + 1)) || (cur <= cols + 1) || (cur >= cols * (rows - 2))
		}
		out.replaceAll(x -> x = arrToFen(x));
		//println(out);
		return out;
	}
	
	/** 
	 * Executes a legal move 
	 * @param piece Character representation of piece
	 * @param mfen FEN coordinate of square player wants to move piece to
	 * @param afen FEN coordinate of square player wants to shoot arrow to
	 * @return Whether move is legal
	 */
	public boolean move(char piece, int mfen, int afen) {
		//getting initial fen of piece in pfen.
		int pfen = -1;
		if(piece >= 'a' && piece <= 'd') {
			pfen = black[piece - 'a'];
		} else if(piece >= 'A' && piece <= 'D') {
			pfen = white[piece - 'A'];
		} else //if piece isn't a-d or A-D
			return false;
		
		//return false if arrow or move location aren't valid
		if(!findMove(board,pfen).contains(mfen)) return false;
		
		//set current location of piece to be empty so arrow can be fired at previous location
		//reset location to have piece in case of failure
		setState(pfen, 0);
		if(!(findMove(board, mfen).contains(afen))) {
			setState(pfen, piece);
			return false;
		}
		
		
		//set locations passed into method to be the same piece and arrow
		setState(mfen, piece);
		setState(afen, -1);
		
		if(piece >= 'a' && piece <= 'd') {
			black[piece - 'a'] = mfen;
		} else {
			white[piece - 'A'] = mfen;
		}
		//after piece is moved, return true to signal that move is successful
		//println("moved " + piece + " from " + pfen + " to " + mfen + " shooting " + afen);
		return true;
	}
	
	/*
	 * Sets board state to the one loaded
	 * notation similar to FEN
	 * digit = empty
	 * x = arrow
	 * lowercase a = black piece,
	 * uppercase A = white piece
	 * digit: number of empty spaces
	 */
	
	/**
	 * Sets the state of the board to an input pseudo-FEN string:
	 * The board is described left to right, top to bottom. 
	 * White's pieces are capitalized letters, Black's are lowercase.
	 * Empty space is denoted by a digit followed by a space. The digit is how many empty spaces in a row there are.
	 * Arrows are denoted similarly, but with an 'x' instead of a space.
	 * 
	 * @param boardState A string containing the FEN board state
	 * @return -1 returned for failed load
	 */
	public int loadBoard(String boardState) {
		int space = 0;
		int whiteCount = 0;
		int blackCount = 0;
		int out = 0;
		for(int i = 0; i < boardState.length(); i++) {
			//in the case that there isn't a number before x. shouldn't happen but who knows
			if(boardState.charAt(i) == 'x' ) {
				setState(space, -1);
				out++;
				space++;
			}
			//if it's a piece
			else if(Character.isUpperCase(boardState.charAt(i))) {
				//add to the list of piece locations. They will be "placed" later.
				if(whiteCount < 4) white[whiteCount] = space;
				else return -1;
				space++;
				whiteCount++;
			} else if(Character.isLowerCase(boardState.charAt(i))) {
				if(blackCount < 4) black[blackCount] = space;
				else return -1;
				space++;
				blackCount++;
			} 
			//if it's a digit, read the digit and then the character after, then fill that number of spaces with that state.
			else if(Character.isDigit(boardState.charAt(i))) {
				// keep track of how many spaces to mark empty
				int numSpaces = 0;
				if(boardState.charAt(i) == '0') {
					numSpaces = 10;
				} else {
					numSpaces = boardState.charAt(i) - '0';
				}
				
				//the data to be repeated
				int fill = 0;
				if(i + 1 >= boardState.length()) fill = 0;
				else if(boardState.charAt(i + 1) == 'x') {
					fill = -1;
					i++;
					
					//increase count of arrows shot
					out += numSpaces;
					
				} else if(boardState.charAt(i + 1) == ' ') {
					fill = 0;
					i++;
				}
				
				//set spaces to be empty/blocked
				for(int j = 0; j < numSpaces; j++) {
					setState(space + j, fill);
				}
				space += numSpaces;
				
				/* Method for parsing multiple digits... I'm not exactly confident in this yet.
				int num = 0;
				do {
					//shifts all digits to left
					num *= 10;
					//add character to num
					num += boardState.charAt(i) - '0';
					i++;
					if(i >= boardState.length()) break;
				} while(Character.isDigit(boardState.charAt(i)));
				//println("num " + num);
				//println("index: " + i);
				
				//after the entire number is extracted, strip it down until it works as a row on the board.
				while(num + i < (rows * cols)) {
					num /= 10;
				}*/
				
			}	
		}
		
		for(int i = 0; i < white.length; i++) {
			setState(white[i], 'A' + i);
			//print(white[i] + ", ");
		}
		println();
		for(int i = 0; i < black.length; i++) {
			setState(black[i], 'a' + i);
			//print(black[i] + ", ");
		}
		println();
		
		if(whiteCount < 4 || blackCount < 4) {
			println("Warning: incorrect amount of pieces");
		}
		
		return out;	
	}
	
	public String getFENState() {
		String out = "";
		for(int i = 0; i < rows; i++) {
			for(int j = 0; j < cols; j++) {
				
				
				int cur = getState(i * 10 + j);
				
				//println((10 * i + j) + " has value " + cur);
				
				//if cur is a piece
				if((cur >= 'A' && cur <= 'D') || (cur >= 'a' && cur <= 'd')) {
					out += (char)cur;
					
				} else if(cur == 0 || cur == -1) {
					//check how many times the character is repeated
					int check = cur;
					int repeats = 0;
					while(cur == check && j + repeats < 10) {
						repeats++;
						cur = getState(10 * i + j + repeats);
					}
					
					//println(check + " repeats " + repeats + " times.");
					
					//add to output string
					if(repeats == 10) out += '0';
					else out += repeats;
					
					//add space if space, x if arrow
					if(getState(i * 10 + j) == 0) out += ' ';
					else out += 'x';
					j += repeats - 1;
				}
			}
			out += "/";
		}
		return out;
	}
	
	
	
	/**
	 * Calculates the minimum number of moves it would take for a player to move to a space
	 * @param turn Input <true> to return array with white's queen heuristic. Input <false> to return black's
	 * @return a matrix such that for a square's fen value <f>, the <f>th entry is the number of moves it would take to move a piece there.
	 */
	public int[] qHeuristic(boolean turn) {
		int[] graph = new int[(cols + 2) * (rows + 2)];
		//can probably do this with a queue
		ArrayList<Integer> considering = new ArrayList<Integer>();
		Arrays.fill(graph, Integer.MAX_VALUE);
		/*for(int i = 0; i < 12; i++) {
			for(int j = 0; j < 12; j++) {
				graph[j][i] = Integer.MAX_VALUE;
			}
		}
		*/
		
		if(turn) {
			for(int i = 0; i < white.length; i++) {
				setState(graph, white[i], 0);
				considering.add(white[i]);
			}
		} else {
			for(int i = 0; i < black.length; i++) {
				setState(graph, black[i], 0);
				considering.add(black[i]);
			}
		}
		
		//print2D(graph);
		
		//set field to be deep copy of board
		int[] field = new int[(cols + 2) * (rows + 2)];
		field = board.clone();
		/*for(int i = 0; i < field.length; i++) {
			field[i] = board[i].clone();
		}*/
		
		
		//this is where the queue would probably be nice
		int i = 1;	
		while(!considering.isEmpty()) {
			
			//variable that stays constant even when considering is being added to
			int limit = considering.size();
			//for every currently considered vertex
			for(int j = 0; j < limit; j++) {
				//get all unexplored vertices
				ArrayList<Integer> moves = findMove(field, considering.get(j));
				for(int k : moves) {
					//add vertices to graph with distance
					setState(graph, k, i);
					//add vertices to considering list
					considering.add(k);
					
					//original plan, would block off later moves in same loop.
					//setState(field, k, -1);
				}
				//println(moves);
				//println();
			}
			//remove every vertex considered from the considering lsit
			for(int j = 0; j < limit; j++) {
				if(!considering.isEmpty()) considering.remove(0);
			}
			
			//block off all vertices traveled to.
			for(int j : considering) {
				setState(field, j, -1);
			}
			//debugPrint(graph);
			i++;
		}
		//debugPrint(graph);
		return graph;
	}
	
	/**
	 * Calculates the minimum number of moves it would take for a player to move to a space if they could only move 1 space at a time.
	 * @param turn Input <true> to return array with white's queen heuristic. Input <false> to return black's
	 * @return a matrix such that for a square's fen value <f>, the <f>th entry is the number of moves it would take to move a piece there.
	 */
	public int[] kHeuristic(boolean turn) {
		int[] graph = new int[(cols + 2) * (rows + 2)];
		//can probably do this with a queue
		ArrayList<Integer> considering = new ArrayList<Integer>();
		Arrays.fill(graph, Integer.MAX_VALUE);
		/*for(int i = 0; i < 12; i++) {
			for(int j = 0; j < 12; j++) {
				graph[j][i] = Integer.MAX_VALUE;
			}
		}
		*/
		
		if(turn) {
			for(int i = 0; i < white.length; i++) {
				setState(graph, white[i], 0);
				considering.add(white[i]);
			}
		} else {
			for(int i = 0; i < black.length; i++) {
				setState(graph, black[i], 0);
				considering.add(black[i]);
			}
		}
		
		//print2D(graph);
		
		//set field to be deep copy of board
		int[] field = new int[(cols + 2) * (rows + 2)];
		field = board.clone();
		/*for(int i = 0; i < field.length; i++) {
			field[i] = board[i].clone();
		}*/
		
		
		//this is where the queue would probably be nice
		int i = 1;	
		while(!considering.isEmpty()) {
			
			//variable that stays constant even when considering is being added to
			int limit = considering.size();
			//for every currently considered vertex
			for(int j = 0; j < limit; j++) {
				
				//get all unexplored vertices, using a single loop of each direction of findmove method.
				//NOTE: accessing arrays directly. Might break if data reformatted.
				int cur = considering.get(j);
				for(int dir : RAWDIR) {
					if(field[fenToArr(cur) + dir] == 0) {
						//set space in output to be current iteration of loop
						graph[fenToArr(cur) + dir] = i;
						
						//add vertices to considering list
						considering.add(arrToFen(fenToArr(cur) + dir));
						
						//block off that square in field
						//setState(field, fenToArr(j) + dir, -1);
					}
				
				}
				//println(moves);
				//println();
			}
			//remove every vertex considered (but not added to the list within the last loop) from considering.
			for(int j = 0; j < limit; j++) {
				if(!considering.isEmpty()) considering.remove(0);
			}
			
			//block off all squares moved to earlier.
			for(int j : considering) {
				setState(field, j, -1);
			}
			//debugPrint(graph);
			i++;
		}
		return graph;
	}
	
	/*public void print2D(int[][] arr) {
		for(int i = 0; i < 10; i++) {
			for(int j = 0; j < 10; j++) {
				if(getState(arr, 10 * i + j) == -1) print(-1);
				else if(getState(arr, 10 * i + j) == Integer.MAX_VALUE) print (" X");
				else print(" " + getState(arr, 10 * i + j));
			}
			println();
		}
	}*/
	
	public void debugPrint(int[] arr) {
		for(int i = 0; i < arr.length; i++) {
			switch(arr[i]) {
			case -1: print(-1);
			break;
			case Integer.MAX_VALUE: print (" X");
			break;
			default: print(" " + arr[i]);
			break;
			}
			if(i % 12 == 11) println();
		}
		println();
		
		/*for(int i = 0; i < 100; i++) {
			print(getState(arr,i) + " ");
			if(i % 10 == 9) println();
		}*/
		
		//debug coordinates
		/*for(int i = 0; i < board.length; i++) {
			print(i + " ");
			if(i % 12 == 11) println();
		}
		
		for(int i = 0; i < board.length; i++) {
			print(arrToFen(i) + " ");
			if(i % 12 == 11) println();
		}
		println("\nfenToArr");
		
		for(int i = 0; i < 100; i++) {
			print(fenToArr(i) + " ");
			if(i % 10 == 9) println();
		}*/
		
		
	}
	
	//This is calculating territories twice when prompted. Figure that out.
	public int getTerritory(boolean white){
		int[] w = new int[rows * cols];
		int[] b = new int[rows * cols];
		
		int[] temp = qHeuristic(true);
		for(int i = 0; i < rows * cols; i++) {
			w[i] = temp[fenToArr(i)];
		}
		temp = qHeuristic(false);
		for(int i = 0; i < rows * cols; i++) {
			b[i] = temp[fenToArr(i)];
		}
		
		int out = 0;
		for(int i = 0; i < w.length; i++) {
			//if white and white's distance is shorter or if black and black's distance is shorter
			//I tried to do it with an xor but the <= wouldn't flip :(
			if((white && w[i] < b[i]) || (!white && b[i] < w[i])) out++;
		}
		return out - 4;
	}
	
	
	public int tq(boolean white) {
		int sum = 0;
		int[] w = qHeuristic(true);
		int[] b = qHeuristic(false);
		for(int i = 0; i < rows * cols; i++) {
			if(getState(w,i) != 0 && getState(w,i) != Integer.MAX_VALUE) {
				if(white) sum += delta(getState(w,i), getState(b,i));
				else sum += delta(getState(b,i), getState(w,i));
			}
		}
		return sum;
	}
	
	/**
	 * 
	 * @param n Distance evaluation for player in question
	 * @param m Distance evaluation for opposing player
	 * @return
	 */
	public float delta(int n, int m) {
		float kappa = 0.2f;
		if(n == m) {
			if(n == Integer.MAX_VALUE) return 0;
			return kappa;
		}
		if(n < m) return 1;
		return -1;
	}
	
	//Getters/Setters
	
	/*public void print2DRaw(int[][] arr) {
		for(int i = 0; i < arr.length;i++) {
			for(int j = 0; j < arr[0].length;j++) {
				print(arr[j][i]);
			}
			println();
		}
	}*/
	
	public void getPos() {
		for(int i : white) {
			print(i + " ");
		}
		println();
		for(int i : black) {
			print(i + " ");
		}
		println();
	}
	
	//unit conversion
	
	//converts "fen" coordinates to array number. 
	private int fenToArr(int fen) {
		return fen + cols + 3 + 2 * (fen / cols);
	}
	
	private int arrToFen(int arr) {
		
		// return -1 if off of board. There shouldn't be a reason to include this, though.
		//if((arr%(cols + 2) == 0) || (arr%(cols+2) == (cols + 1)) || (arr <= cols + 1) || (arr >= (cols + 2) * (rows + 1))) return -1;
		
		return (arr - cols - 3)  - 2 * ( (arr - cols - 3) / (cols+2)) ;
	}
	
	public int getState(int fen) {
		return board[fenToArr(fen)];
	}
	
	/* deprecated
	 * public int getState(int[][] arr, int fen) {
		return arr[fen%cols+1][fen/rows+1];
	}*/
	
	public int getState(int[] arr, int fen) {
		return arr[fenToArr(fen)];
	}
	
	public void setState(int fen, int state) {
		//board[fen%cols + 1][fen/rows + 1] = state;
		board[fenToArr(fen)] = state;
	}
	
	/* Deprecated
	 * public void setState(int[][] arr, int fen, int state) {
		arr[fen%cols + 1][fen/rows + 1] = state;
	}*/
	
	public void setState(int[] arr, int fen, int state) {
		arr[fenToArr(fen)] = state;
	}
}
