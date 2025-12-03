
public class AmazonsMain extends ConsoleProgram {
	public void run() {
		
		GameManager game = new GameManager();
		game.runGame();
		
		/* testing loading/getting board from FENState string
	 	Board board = new Board(10,10);
		 
		board.loadBoard("3 a2 b3 /9x1 /2x3 2x3 /c8 d/0 /0 /A8 B/0 /0 /3 C2 D3 /");
		board.printGame();
		
		println(board.getState(0));
		
		int[][] foo = board.qHeuristic(false);
		
		println("\n q heuristic board now:");
		
		board.print2D(foo);
		
		board.printGame();
		
		println(board.getFENState());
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
