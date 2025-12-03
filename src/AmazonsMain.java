
public class AmazonsMain extends ConsoleProgram {
	public void run() {
		
		GameManager game = new GameManager();
		game.runGame();
				
		//testing 
	 	/*Board board = new Board(10,10);
		 
		board.loadBoard("D4 1x4 /3 1x1 1x1 1x2 /2 4x1 1x1 1x/1 4x1 c2x1 /1x1 1x1 4x2 /3 3xA3 /1 3x2 3x1 /2x3 2xd2 /b1x2 1x1 2xa1 /1xB2x2 C2x1 ");
		board.printGame();
		
		println(board.getState(0));
		
		int[] foo = board.kHeuristic(true);
		
		println("\n k heuristic board now:");
		
		board.debugPrint(foo);
		
		board.printGame();
		
		println(board.getFENState());
		
		println("White territory " + board.getTerritory(true));
		println("Black territory " + board.getTerritory(false));
		*/
		/*
		// debug grid
		for(int i = 0; i < 144; i++) {
			if(i < 10) print("  " + i + " ");
			else if(i > 99) print(i + " ");
			else print(" " + i + " ");
			if(i % 12 == 11) println();
		}
		for(int i = 0; i < 100; i++) {
			if(i < 10) print("  " + i + " ");
			else if(i > 99) print(i + " ");
			else print(" " + i + " ");
			if(i % 10 == 9) println();
		}
		
		
		//println(board.readAlg("a9"));
		//println(board.getState(board.readAlg("j4")));
		
		println(board.move('D', 14, 69));
		board.printGame();
		board.move('b', 33, 3);
		board.printGame();
		*/
		
	}

}
