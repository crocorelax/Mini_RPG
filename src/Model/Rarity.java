package Model;

public enum Rarity {
		ERROR,
		COMMON,
		UNCOMMON,
		RARE,
		EPIC,
		LEGENDARY,
		MYTHICAL;
		
		public boolean isAtMost(Rarity other) {
	        return this.ordinal() <= other.ordinal();
	    }
}
