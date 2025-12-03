

public class GameManager extends ConsoleProgram {
	private Board board;
	
	// starts at 1. odd turn number means player 1 plays, even means player 2.
	private int turn;
	
	
	/*
	 * this class should handle all processes of playing the game: 
	 * asking for input, parsing moves, printing the board when it is appropriate.
	 * Main should be able to call only one method and have the game immediately run
	 * (Main may handle printing rules, credits?)
	 */
	
	public GameManager() {
		board = new Board(10,10);
		turn = 1;
	}
	
	//treat this like main
	public void runGame() {
		println("The Game of Amazons\n"
				+ "implementation by Eric Liu");
		boolean play = true;
		while(true) {
			String foo = readLine("Type \"rules\" for rules, \"play\" to play, \"exit\" to exit.\n");
			if(foo.equalsIgnoreCase("rules")) {
				println("The Game of Amazons is a 2-player game distantly related to Go and Chess.\n"
						+ "The goal of the game is to be the last player able to make a legal move.\n\n"
						+ "On a player's turn, they must:\n\n"
						+ "1) move one of their pieces like a chess queen (move horizontally, vertically, or diagonally for as many spaces are open)\n"
						+ "2) \"shoot an arrow\" to another square that could be moved to from this position.\n\n"
						+ "Squares with other pieces or arrows on them cannot be moved to or through.\n\n"
						+ "The game ends once distinct territories have been settled.\n"
						+ "The player with the larger territory will win, since their opponent will run out of available moves first\n");
			}
			if(foo.equalsIgnoreCase("play")) {
				break;
			} 
			if(foo.equalsIgnoreCase("load")) {
				boolean temp = false;
				while(true) {
					
					String tempIn = readLine("Input FENState string. If you don't what that means type \"exit\"\n");
					if(tempIn.equalsIgnoreCase("exit")) {
						break;
					} else {
						int turns = board.loadBoard(tempIn);
						if(turns == -1) {
							println("Failed load");
							board.loadDefault();
							break;
						}
						turn = turns + 1;
						temp = true;
						println("Load successful.");
						break;
					}
				}
				if(temp) break;
			}
			if(foo.equalsIgnoreCase("exit")) {
				play = false;
				break;
			}
		}
		
		//do not break out of loop until game ends.
		
		//number of times player has been prompted.
		//should only print board the first time.
		int tries = 1;
		
		while(play) {
			/*
			 * structure:
			 * print board.
			 * ask for input
			 * parse input: 
			 * if "board", then print board again. If "help", then print instructions.
			 * if "surrender", if there are still moves for the player, ask for confirmation, then end game.
			 *  
			 * otherwise
			 * first char after whitespace (or comma) is piece, if white, make char uppercase, if black, make char lowercase
			 * next 2 chars after whitespace (or comma, you get the point) is move alg not
			 * next 2 chars after whitespace is arrow alg not.
			 * if alg not parser returns -1 any time, get input again
			 * (alg not parser should handle returning -1 if moves or pieces don't exist)
			 * 
			 * move. if move returns -1, get input again
			 * 
			 * increment turn counter. 
			 */
			
			if(tries == 1) {
				board.printGame();
				println("Turn " + turn + ", player " + (2 - (turn % 2)) + " to move");
				println("Enter a move, or \"help\" for help");
			}
			
			//Should be done with a switch statement? Maybe?
			String input = readLine("");
			if(input.equalsIgnoreCase("help")) {
				println("Enter moves in the format: [piece] [move square] [arrow square]");
				println("All squares use algebraic notation: using the letter of the column and the number of the row of the square.");
				println("ex: \"D e9 j4\" \"b e0 d0\" (note that you can type 0 instead of 10)");
				println("\nTo see the board again, type \"board\"."
						+ "\nIf you would like to save the board and continue playing later, type \"save\" and copy the text spitted out."
						+ "\nYou can resume this game at a later time if you type \"load\" on the start screen and paste this string in.");
				//println("\nTo surrender, type \"surrender\".");

			} else if(input.equalsIgnoreCase("board")) {
				board.printGame();
				println("Turn " + turn + ", player " + (2 - (turn % 2)) + " to move");

			} else if(input.equalsIgnoreCase("score")) {
				System.out.println("White's territory: " + board.getTerritory(true));
				System.out.println("Black 's territory: " + board.getTerritory(false));
				if(turn % 2 == 1) System.out.println("Evalutation for white: " + board.tq(true));
				else System.out.println("Evalutation for black: " + board.tq(false));
			} else if(input.equalsIgnoreCase("save")) {
				System.out.println(board.getFENState());
			} else if(input.equalsIgnoreCase("exit")) {
				break;
			}
			
			else {
				char piece = ' ';
				for(int i = 0; i < input.length() - 1; i++) {
					if(Character.isAlphabetic(input.charAt(i))) {
						piece = input.charAt(i);

						if(turn%2 == 1) piece = Character.toUpperCase(piece);
						else piece = Character.toLowerCase(piece);

						input = input.substring(i+1);
						break;
					}
				}

				//println(piece);

				int[] temp = parseAlgNot(input);

				int move = temp[0];
				//println(move);

				//substring input so readAlgNot can start where it stopped off
				if(temp[1] >= 0 && temp[1] < input.length()) {
					input = input.substring(temp[1]);
				}
				//println(input);

				int arrow = parseAlgNot(input)[0];

				boolean legal = board.move(piece, move, arrow);

				if(legal) {
					println("Moved " + piece + " to " + toAlg(move) + ", shot " + toAlg(arrow) + "\n");
					//board.getPos();
					turn++;
					tries = 0;
				} else println("Illegal move");
				
			}
			tries++;
			println();
		}
	}
	
	/**
	 * 
	 * @param str
	 * @return an int array of length 2. The first entry is the fen coordinate. The second entry is the index it stopped on.
	 */
	public String toAlg(int fen) {
		if(fen < 0 || fen >= board.cols * board.rows) {
			return "oob";
		}
		
		String out = "";
		out += (char)('a' + fen % board.cols);
		out += board.rows - fen / board.cols;
		return out;
	}
	
	public int[] parseAlgNot(String str) {
		int[] out = {-1,-1};
		int i = 0;
		char temp = '_';
		
		//println(str);
		
		//scan string for first alphabetic character
		/*do {
			i++;
			if(i >= str.length()) return out;
		}
		while(!Character.isAlphabetic(str.charAt(i)));
		*/
		
		for(int j = 0; j < str.length(); j++) {
			//println("Testing alphabetic: " + str.charAt(j));
			if(Character.isAlphabetic(str.charAt(j))) {
				temp = str.charAt(j);
				i = j;
				break;
			}
		}
		if(temp == '_') return out;
		
		
		temp = Character.toLowerCase(str.charAt(i));
		//println("Column " + temp);
		
		//return fail if it isn't a letter that corresponds to a row
		if(temp < 'a' || temp > 'a' + board.cols - 1) return out;
		//finally, add value of row to fen value
		out[0] = temp - 'a';
		//println("out[0]: " + out[0]);
		out[1] = i;
		//println("index: " + i);
		
		//scan string from here for next digit
		while(!Character.isDigit(str.charAt(i))) {
			i++;
			if(i >= str.length()) return new int[] {-1,-1};
		}

		//extract the entire number from the rest of the algebraic notation
		//This is done by repeatedly taking chars from the string and adding them into an int
		int num = 0;
		do {
			//shifts all digits to left
			num *= 10;
			//add character to num
			num += str.charAt(i) - '0';
			i++;
			if(i >= str.length()) break;
		} while(Character.isDigit(str.charAt(i)));
		//println("num " + num);
		//println("index: " + i);
		
		//after the entire number is extracted, strip it down until it works as a row on the board.
		while(num > board.rows) {
			num /= 10;
		}
		
		out[1] = i;
		
		//println(out);
		
		if(num == 0) {
			return out;
		}

		//println("out[0]: " + out[0]);
		out[0] += board.cols * (board.rows - num);
		//println("col fen: " + board.cols * (board.rows - num));
		return out;

		
	}
	
	public void loadBoard(String boardState) {
		int temp = board.loadBoard(boardState);
		turn = temp + 1;
	}
	
}
