# Hold Your Horses

<a href='https://fabricmc.net'><img alt="fabric" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/fabric_vector.svg"></a>
<a href='https://neoforged.net/'><img alt="neoforge" height="56" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/supported/neoforge_vector.svg"></a> <a href='https://www.youtube.com/watch?v=EvAhPPejzBQ'><img alt="bailey" height="56" src="https://raw.githubusercontent.com/Kayladillo/myimagehub/12ee0de5f2f6dc74d6f3327516517b90c9ffd7b5/cozy.svg"></a>

Hold Your Horses adds carts, wagons and plows for your horses to pull, and makes riding them feel more natural!

![A plow, wagon and cart, each hitched to a horse](https://raw.githubusercontent.com/evanbones/Hold-Your-Horses/stonecutter/images/vehicles.png)

## Vehicles

* **Cart**: carries up to two chests and a rider.

![A horse pulling a cart loaded with a double chest](https://raw.githubusercontent.com/evanbones/Hold-Your-Horses/stonecutter/images/cart.png)

* **Wagon**: seats two, with room for a mob in the back.

![A player driving a covered wagon](https://raw.githubusercontent.com/evanbones/Hold-Your-Horses/stonecutter/images/wagon.png)

* **Plow**: works the ground behind the horse and can hold a chest. Use a hoe on it to till, a shovel to make paths, or
  shears to harvest and replant grown crops. With a chest on board, it collects drops and plants the seeds inside.

![A player plowing a strip of farmland](https://raw.githubusercontent.com/evanbones/Hold-Your-Horses/stonecutter/images/plow.png)

Use a vehicle on a tamed horse, donkey or mule to hitch it. Sneak and use it with an empty hand to unhitch it, and again
to hitch it back up. Sneak and use a chest on a vehicle to load it.

Every vehicle comes in all vanilla wood types, including Pale Oak (26.1+) and Poplar (26.3+).

![Wagons, carts and plows in different wood types](https://raw.githubusercontent.com/evanbones/Hold-Your-Horses/stonecutter/images/wood_types.png)

## Horses

* Horses trot by default and gallop when you sprint, building up and losing speed gradually.
* Jump while standing still to rear.
* New walking, trotting, galloping, and jumping animations.
* Steering, trotting, rearing, and each part of the animations can be turned off separately in the config.
* Optional fixed speed, jump strength, and health for every horse, donkey, and mule.

![A player galloping on a horse](https://raw.githubusercontent.com/evanbones/Hold-Your-Horses/stonecutter/images/gallop.png) 

![A horse rearing with its rider](https://raw.githubusercontent.com/evanbones/Hold-Your-Horses/stonecutter/images/rear.png) 

![A horse jumping over a fence](https://raw.githubusercontent.com/evanbones/Hold-Your-Horses/stonecutter/images/jump.png)

Everything can be changed in `config/hold_your_horses.json`, or in game with [YACL](https://modrinth.com/mod/yacl)
installed.

## Compatibility

With [Every Compat](https://www.curseforge.com/minecraft/mc-mods/every-compat) installed on 1.21.1 or 26.1, the mod adds
matching vehicles for wood types from other mods.

With [Carry On](https://modrinth.com/mod/carry-on), use a carried chest on a cart or plow to load it, and sneak and use
a loaded chest with empty hands to carry it away.

## For developers

Other mods can use `com.evandev.hold_your_horses.api.HoldYourHorsesApi` to hitch, unhitch, and query vehicles. The
`hold_your_horses:pulls_vehicles` entity tag decides which animals can pull.

## License

![Code license (MIT)](https://img.shields.io/badge/code%20license-MIT-green.svg?style=flat-square)
![Asset license (ARR)](https://img.shields.io/badge/asset%20license-ARR-red.svg?style=flat-square)

This project uses a dual-license model:

Code: All source code found in this repository is licensed under the MIT License.

Resources: All assets, including textures and models, are All Rights Reserved.
