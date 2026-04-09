package Model.Items;

import org.newdawn.slick.Image;

import Model.Rarity;

public interface Item {
	public String getName();
	public Rarity getRarity();
	public Image getImage();
}
