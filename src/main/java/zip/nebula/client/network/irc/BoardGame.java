package zip.nebula.client.network.irc;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

public abstract class BoardGame {
   public final IrcMinigameType gameType;
   public final int[] cells;
   public int currentPlayer;
   public int winner;
   public boolean finished;
   @JvmField
   public static final int STABLE_MASK = 8;

   public BoardGame(IrcMinigameType gameType2) {
      this.gameType = gameType2;
      this.cells = new int[this.gameType.getCount() * this.gameType.getCountPrimary()];
      this.currentPlayer = 1;
   }

   public final IrcMinigameType getGameType() {
      return this.gameType;
   }

   public final int[] getCells() {
      return this.cells;
   }

   public final int getCurrentPlayer() {
      return this.currentPlayer;
   }

   public final void setCurrentPlayer(int currentPlayer2) {
      this.currentPlayer = currentPlayer2;
   }

   public final int getWinner() {
      return this.winner;
   }

   public final void setWinner(int winner2) {
      this.winner = winner2;
   }

   public final boolean isGameOver() {
      return this.finished;
   }

   public final void setGameOver(boolean finished2) {
      this.finished = finished2;
   }

   public final int getCellAt(int idx, int index) {
      return this.cells[idx * this.gameType.getCount() + index];
   }

   public final int countPieces(int idx) {
      int[] cells2 = this.cells;
      int index = 0;
      int index2 = 0;

      for (int i = cells2.length; index2 < i; index2++) {
         int index3 = cells2[index2];
         if (index3 == idx) {
            index++;
         }
      }

      return index;
   }

   public final boolean isInBounds(int idx, int index) {
      return ((0 <= idx) && (idx < this.gameType.getCountPrimary())) && ((0 <= index) && (index < this.gameType.getCount()));
   }

   public final void determineWinnerByCount() {
      this.winner = this.countPieces(1) > this.countPieces(2) ? 1 : (this.countPieces(2) > this.countPieces(1) ? 2 : 0);
      this.finished = true;
   }

   public abstract boolean isValidMove(int idx);

   public abstract boolean applyMove(int idx);
}
