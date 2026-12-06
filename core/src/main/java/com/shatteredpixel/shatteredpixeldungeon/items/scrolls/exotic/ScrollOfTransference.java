/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items.scrolls.exotic;

import static com.shatteredpixel.shatteredpixeldungeon.Dungeon.hero;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.effects.Transmuting;
import com.shatteredpixel.shatteredpixeldungeon.items.BrokenSeal;
import com.shatteredpixel.shatteredpixeldungeon.items.EquipableItem;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.Armor;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.InventoryScroll;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;

public class ScrollOfTransference extends ExoticScroll {

	{
		icon = ItemSpriteSheet.Icons.SCROLL_TRANSFERENCE;

		unique = true;

		talentFactor = 2f;
	}

	protected static boolean identifiedByUse = false;

	@Override
	public void doRead() {
		if (!isKnown()) {
			identify();
			curItem = detach(curUser.belongings.backpack);
			identifiedByUse = true;
		} else {
			identifiedByUse = false;
		}

		GameScene.show(new WndTransference());
	}

	public static boolean enchantable(Item item) {
		return (item instanceof Weapon || item instanceof Armor)
				&& item.isUpgradable();
	}


	public static class WndTransference extends Window {

		private static final int BTN_SIZE = 32;
		private static final float GAP = 2;
		private static final float BTN_GAP = 12;
		private static final int WIDTH = 116;

		protected ItemButton btnBefore;
		protected ItemButton btnAfter;
		protected RedButton btnTransference;

		private Item itemBefore;
		private Item itemAfter;



		public WndTransference() {
			super();

			IconTitle titlebar = new IconTitle();
			titlebar.icon( new ItemSprite(new ScrollOfTransference()) );
			titlebar.label( Messages.get(this, "title") );
			titlebar.setRect( 0, 0, WIDTH, 0 );
			add( titlebar );

			RenderedTextBlock message =
					PixelScene.renderTextBlock(Messages.get(this, "desc"), 6);
			message.maxWidth( WIDTH );
			message.setPos(0, titlebar.bottom() + GAP);
			add( message );

			btnBefore = new ItemButton() {
				@Override
				protected void onClick(){
					super.onClick();
					GameScene.selectItem(new WndBag.ItemSelector() {

						public String textPrompt() {
							return Messages.get(this, "before_prompt");
						}

						@Override
						public boolean itemSelectable(Item item) {
							return enchantable(item) && item != itemAfter;
						}

						@Override
						public void onSelect(Item item) {
							if (!itemSelectable(item)) {
								//do nothing, should only happen when window is cancelled
							} else if (item.unique) {
								GLog.w( Messages.get(WndTransference.class, "cant_unique"));
							} else if (!item.isIdentified()) {
								GLog.w(Messages.get(WndTransference.class, "cant_unknown"));
							} else {
								itemBefore = item;
								item(itemBefore);
							}
							checkTransfer();
						}
					});
				}
			};
			btnBefore.setRect( (WIDTH - BTN_GAP) / 2 - BTN_SIZE, message.top() + message.height() + GAP, BTN_SIZE, BTN_SIZE );
			if (itemBefore != null) {
				btnBefore.item(itemBefore);
			} else {
				btnBefore.item(new WndBag.Placeholder(ItemSpriteSheet.WEAPON_HOLDER));
			}
			add( btnBefore );

			btnAfter = new ItemButton() {
				@Override
				protected void onClick(){
					super.onClick();
					GameScene.selectItem(new WndBag.ItemSelector() {

						public String textPrompt() {
							return Messages.get(this, "after_prompt");
						}

						@Override
						public boolean itemSelectable(Item item) {
							return (enchantable(item) || item instanceof SpiritBow)
									 && item != itemBefore; //So we can enchant spiritbow with it
						}

						@Override
						public void onSelect(Item item) {
							if (!itemSelectable(item)) {
								//do nothing, should only happen when window is cancelled
							} else if (!item.isIdentified()) {
								GLog.w(Messages.get(WndTransference.class, "cant_unknown"));
							} else {
								itemAfter = item;
								item(itemAfter);
							}
							checkTransfer();
						}
					});
				}
			};
			btnAfter.setRect( btnBefore.right() + BTN_GAP, btnBefore.top(), BTN_SIZE, BTN_SIZE );
			if (itemAfter != null) {
				btnAfter.item(itemAfter);
			} else {
				btnAfter.item(new WndBag.Placeholder(ItemSpriteSheet.WEAPON_HOLDER));
			}
			add( btnAfter );

			btnTransference = new RedButton( Messages.get(this, "transfer") ) {
				@Override
				protected void onClick() {
					super.onClick();

					if( (itemBefore instanceof MeleeWeapon && !(itemAfter instanceof MeleeWeapon))
							|| (itemBefore instanceof Armor && !(itemAfter instanceof Armor))
							|| (itemBefore instanceof MissileWeapon && !(itemAfter instanceof MissileWeapon)))
					{
						GLog.w( Messages.get(WndTransference.class, "different_type"));
						hide();
						return;
					}

					int newUpgrade = Math.max(itemAfter.trueLevel(),
						(itemBefore.trueLevel() + 1) / 2);

					String newName = "";

					if(itemBefore instanceof Weapon) {
						newName = ((Weapon) itemBefore).enchantment != null ? ((Weapon) itemBefore).enchantment.name(itemAfter.name()) : itemAfter.name() ;
					} else if(itemBefore instanceof Armor) {
						newName = ((Armor) itemBefore).glyph != null ? ((Armor) itemBefore).glyph.name(itemAfter.name()) : itemAfter.name();
					}




					String bodyText = Messages.get(WndTransference.class, "confirm", newUpgrade, newName);
					GameScene.show(
							new WndOptions(new ItemSprite(new ScrollOfTransference()),
									Messages.titleCase(Messages.get(WndTransference.class, "transfer")),
									bodyText,
									Messages.get(WndTransference.class, "yes"),
									Messages.get(WndTransference.class, "no")) {
								@Override
								protected void onSelect(int index) {
									if (index == 0) {
										doTransfer(newUpgrade);
									}
								}
							}
					);

				}
			};

			btnTransference.enable( false );
			btnTransference.setRect( 0, btnAfter.bottom() + BTN_GAP, WIDTH, 20 );
			add( btnTransference );





			resize(WIDTH, (int)(btnTransference.bottom() + GAP));

		}

		public void checkTransfer() {
            btnTransference.enable(itemBefore != null && itemAfter != null);
		}

		public void doTransfer(int newUpgrade) {

			Sample.INSTANCE.play( Assets.Sounds.READ );
			curItem.detach(curUser.belongings.backpack);
			new ScrollOfTransference().readAnimation();

			if(itemAfter instanceof Armor) {
				((Armor) itemAfter).inscribe(((Armor)itemBefore).glyph);
			} else if(itemAfter instanceof Weapon) {
				((Weapon) itemAfter).enchant(((Weapon)itemBefore).enchantment);
			}
			itemAfter.level(newUpgrade);

			Transmuting.show(curUser, itemBefore, itemAfter);

			if (itemBefore.isEquipped( hero )) {
				((EquipableItem)itemBefore).doUnequip( hero, false );
			}
			itemBefore.detachAll( hero.belongings.backpack );

			if (itemBefore instanceof Armor) {
				BrokenSeal seal = ((Armor) itemBefore).checkSeal();
				if (seal != null){
					Dungeon.level.drop( seal, hero.pos );
				}
			} else if (itemBefore instanceof MissileWeapon) {
				Buff.affect(hero, MissileWeapon.UpgradedSetTracker.class)
						.levelThresholds.put(((MissileWeapon) itemBefore).setID, Integer.MAX_VALUE);
			}

			Item.updateQuickslot();
			hide();
		}

		@Override
		public void onBackPressed() {
			if (identifiedByUse){
				confirmCancelation();
			}
			hide();
		}

		private void confirmCancelation() {
			GameScene.show(new WndOptions(new ItemSprite(new ScrollOfTransference()),
					Messages.titleCase(new ScrollOfTransference().name()),
					Messages.get(InventoryScroll.class, "warning"),
					Messages.get(InventoryScroll.class, "yes"),
					Messages.get(InventoryScroll.class, "no")) {
				@Override
				protected void onSelect(int index) {
					switch (index) {
						case 0:
							curUser.spendAndNext(TIME_TO_READ);
							identifiedByUse = false;
							break;
						case 1:
							GameScene.show(new WndTransference());
							break;
					}
				}

				public void onBackPressed() {
				}
			});
		}
	}
}