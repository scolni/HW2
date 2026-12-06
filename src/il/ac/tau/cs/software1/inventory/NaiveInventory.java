package il.ac.tau.cs.software1.inventory;

/*
 * A simple array-based Inventory (Question 6).
 */
public class NaiveInventory implements Inventory {

	private static final int INITIAL_CAPACITY = 100;

	private Collectible[] collectibles;
	private int count;

	public NaiveInventory() {
		this.collectibles = new Collectible[INITIAL_CAPACITY];
		this.count = 0;
	}

	@Override
	public void collect(Collectible collectible) {
		if (count == collectibles.length) {
			Collectible[] bigger = new Collectible[collectibles.length * 2];
			for (int i = 0; i < count; i++) {
				bigger[i] = collectibles[i];
			}
			collectibles = bigger;
		}
		collectibles[count] = collectible;
		count++;
	}

	@Override
	public float getTotalWeight() {
		float total = 0.f;
		for (int i = 0; i < count; i++) {
			total += collectibles[i].getWeight();
		}
		return total;
	}

	@Override
	public int getCurrentCount() {
		return count;
	}

	// Returns the array of Collectibles that is stored in the field of this class
	public Collectible[] getCollArr() {
		return collectibles;
	}
}
