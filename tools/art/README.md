Own art of Escape from Pixel Dungeon, drawn by scripts (Python 3 with Pillow). `original` has the sheets of Shattered Pixel Dungeon that they start from.

    python3 heroes.py original <out>                    core/src/main/assets/sprites/<class>.png
    python3 items.py original/items.png <out>/items.png core/src/main/assets/sprites/items.png
    python3 title.py original/banners.png <out>         core/src/main/assets/interfaces/banners.png
    python3 scenes.py <out>                             core/src/main/assets/splashes/title, icons for desktop and Android
    python3 camp.py <assets>                            the camp, its buildings and the surface
    python3 oddities.py original <assets>               new items, meetings and enemies, new looks of the usual enemies, tiles and water
    python3 things.py <assets>/sprites/items.png <ItemSpriteSheet.java>   run after items.py: everyday things in place of fantasy items, and their sizes
    python3 characters.py original/sprites <assets>/sprites <assets>/sprites/items.png   run after things.py and oddities.py: neighbors, the other enemies, chests
    python3 talents.py <assets>/sprites/items.png <assets>/custom/talent_icons_custom.png   run after things.py: icons of the new talents
    python3 support.py <assets>/sprites/support.png        hats, companions and finishers for those who support the game

`camp.py` and `oddities.py` write straight into `core/src/main/assets`.
