package com.pvz.game;

import com.badlogic.gdx.utils.Array;
import com.pvz.game.entities.Plant;
import com.pvz.game.entities.Zombie;
import com.pvz.game.entities.plants.*;
import com.pvz.game.entities.projectiles.IcePea;
import com.pvz.game.entities.projectiles.Projectile;
import com.pvz.game.entities.projectiles.Pea;

public class CombatSystem {
    private Array<Plant> plants;
    private Array<Zombie> zombies;
    private Array<Projectile> projectiles;

    public CombatSystem(Array<Plant> plants, Array<Zombie> zombies, Array<Projectile> projectiles) {
        this.plants = plants;
        this.zombies = zombies;
        this.projectiles = projectiles;
    }

    public void update(float delta) {
        // Check if plants should attack
        updatePlantAttacks(delta);

        // Check if zombies should eat
        updateZombieEating();

        // Check projectile collisions
        checkProjectileCollisions();

        // Check cherry bomb explosions
        checkCherryBombExplosions();

        // Check potato mine triggers
        checkPotatomineCollisions();

        // Check spikeweed damage
        checkSpikeweedDamage(delta);
    }

    private void updatePlantAttacks(float delta) {
        for (Plant plant : plants) {
            // Only check shooting plants
            if (plant instanceof Peashooter || plant instanceof Snowpea || plant instanceof Doublepea) {
                checkPlantAttack(plant, delta);
            }
        }
    }

    private void checkPlantAttack(Plant plant, float delta) {
        // Check if there's a zombie in the same row
        boolean zombieInRow = false;
        for (Zombie zombie : zombies) {
            if (zombie.getRow() == plant.getRow() &&
                    zombie.getX() > plant.getX() &&
                    zombie.isAlive() &&
                    zombie.getState() != Zombie.ZombieState.DYING) {
                zombieInRow = true;
                break;
            }
        }

        // If zombie in row, plant should attack
        if (zombieInRow) {
            plant.updateAttackCooldown(delta);
            if (plant.canAttackNow()) {
                shootPea(plant);
                plant.resetAttackCooldown();
            }
        }
    }

    private void shootPea(Plant plant) {
        // Calculate projectile starting position
        float projectileX = plant.getX() + 60;
        float projectileY = plant.getY() + 25;

        if (plant instanceof Peashooter) {
            Pea pea = new Pea(projectileX, projectileY, plant.getRow(), 20);
            projectiles.add(pea);
            System.out.println("Peashooter shoots!");
        } else if (plant instanceof Snowpea) {
            IcePea icePea = new IcePea(projectileX, projectileY, plant.getRow(), 20);
            projectiles.add(icePea);
            System.out.println("Snowpea shoots ice pea!");
        } else if (plant instanceof Doublepea) {
            // Shoot two peas
            Pea pea1 = new Pea(projectileX, projectileY, plant.getRow(), 20);
            projectiles.add(pea1);

            // Second pea slightly behind
            Pea pea2 = new Pea(projectileX - 15, projectileY, plant.getRow(), 20);
            projectiles.add(pea2);
            System.out.println("Doublepea shoots two peas!");
        }
    }

    private void updateZombieEating() {
        for (Zombie zombie : zombies) {
            if (zombie.getState() == Zombie.ZombieState.WALKING) {
                checkZombieReachedPlant(zombie);
            }
        }
    }

    private void checkZombieReachedPlant(Zombie zombie) {
        for (Plant plant : plants) {
            // Skip spikeweed - zombies walk over it
            if (plant instanceof Spikeweed) continue;

            if (plant.getRow() == zombie.getRow()) {
                // Check if zombie reached the plant
                float plantCenterX = Constants.GRID_OFFSET_X + plant.getCol() * Constants.CELL_WIDTH + Constants.CELL_WIDTH / 2f;
                if (zombie.getX() <= plantCenterX + 40 && zombie.getX() >= plantCenterX - 40) {
                    zombie.setTargetPlant(plant);
                    break;
                }
            }
        }
    }

    private void checkProjectileCollisions() {
        for (Projectile projectile : projectiles) {
            if (!projectile.isActive()) continue;

            for (Zombie zombie : zombies) {
                if (zombie.getRow() != projectile.getRow()) continue;
                if (!zombie.isAlive() || zombie.getState() == Zombie.ZombieState.DYING) continue;

                // Check collision
                if (projectile.getBounds().overlaps(zombie.getBounds())) {
                    zombie.takeDamage(projectile.getDamage());

                    // Apply slow effect if it's an ice pea
                    if (projectile instanceof IcePea) {
                        IcePea icePea = (IcePea) projectile;
                        zombie.applySlow(icePea.getSlowDuration(), icePea.getSlowPercentage());
                    }

                    projectile.deactivate();
                    System.out.println("Hit! Zombie health: " + zombie.getHealth());
                    break;
                }
            }
        }
    }

    private void checkCherryBombExplosions() {
        for (Plant plant : plants) {
            if (plant instanceof Cherrybomb) {
                Cherrybomb cherry = (Cherrybomb) plant;

                // Check if cherry should explode
                if (cherry.shouldExplode()) {
                    explodeCherryBomb(cherry);
                    cherry.markExploded();
                }
            }
        }
    }

    private void explodeCherryBomb(Cherrybomb cherry) {
        int cherryRow = cherry.getRow();
        int cherryCol = cherry.getCol();
        int damage = cherry.getExplosionDamage();

        System.out.println("Cherry bomb exploding at (" + cherryRow + ", " + cherryCol + ")");

        // Calculate 3x3 range (center ± 1)
        int minRow = Math.max(0, cherryRow - 1);
        int maxRow = Math.min(Constants.ROWS - 1, cherryRow + 1);
        int minCol = Math.max(0, cherryCol - 1);
        int maxCol = Math.min(Constants.COLS - 1, cherryCol + 1);

        // Damage all zombies in range
        int zombiesHit = 0;
        for (Zombie zombie : zombies) {
            if (!zombie.isAlive() || zombie.getState() == Zombie.ZombieState.DYING) continue;

            int zombieRow = zombie.getRow();

            // Check if zombie is in the affected rows
            if (zombieRow < minRow || zombieRow > maxRow) continue;

            // Calculate zombie's column position
            float zombieX = zombie.getX();
            float zombieCol = (zombieX - Constants.GRID_OFFSET_X) / Constants.CELL_WIDTH;

            // Check if zombie is in the affected columns
            if (zombieCol >= minCol && zombieCol <= maxCol + 1) {
                zombie.takeDamage(damage);
                zombiesHit++;
                System.out.println("Cherry bomb hit zombie at row " + zombieRow + "! Damage: " + damage + ", Remaining HP: " + zombie.getHealth());
            }
        }

        System.out.println("Cherry bomb explosion complete! Hit " + zombiesHit + " zombies in 3x3 range.");
    }

    private void checkPotatomineCollisions() {
        for (Plant plant : plants) {
            if (plant instanceof Potatomine) {
                Potatomine potato = (Potatomine) plant;

                // Only check if armed
                if (!potato.isArmed()) continue;

                int potatoRow = potato.getRow();
                int potatoCol = potato.getCol();

                // Calculate potato's position range
                float potatoLeft = Constants.GRID_OFFSET_X + potatoCol * Constants.CELL_WIDTH;
                float potatoRight = potatoLeft + Constants.CELL_WIDTH;

                // Check if any zombie stepped on it
                for (Zombie zombie : zombies) {
                    if (!zombie.isAlive() || zombie.getState() == Zombie.ZombieState.DYING) continue;
                    if (zombie.getRow() != potatoRow) continue;

                    float zombieX = zombie.getX();

                    // Check if zombie is on the potato mine's cell
                    if (zombieX >= potatoLeft && zombieX <= potatoRight) {
                        // Trigger explosion!
                        explodePotatomine(potato);
                        potato.explode();
                        break;
                    }
                }
            }
        }
    }

    private void explodePotatomine(Potatomine potato) {
        int potatoRow = potato.getRow();
        int potatoCol = potato.getCol();
        int damage = potato.getDamage();

        System.out.println("Potato mine exploding at (" + potatoRow + ", " + potatoCol + ")");

        // Calculate 3 columns range (center, left, right)
        int minCol = Math.max(0, potatoCol - 1);
        int maxCol = Math.min(Constants.COLS - 1, potatoCol + 1);

        // Damage all zombies in range (same row, 3 columns)
        int zombiesHit = 0;
        for (Zombie zombie : zombies) {
            if (!zombie.isAlive() || zombie.getState() == Zombie.ZombieState.DYING) continue;

            // Must be in same row
            if (zombie.getRow() != potatoRow) continue;

            // Calculate zombie's column position
            float zombieX = zombie.getX();
            float zombieCol = (zombieX - Constants.GRID_OFFSET_X) / Constants.CELL_WIDTH;

            // Check if zombie is in the affected columns
            if (zombieCol >= minCol && zombieCol <= maxCol + 1) {
                zombie.takeDamage(damage);
                zombiesHit++;
                System.out.println("Potato mine hit zombie! Damage: " + damage + ", Remaining HP: " + zombie.getHealth());
            }
        }

        System.out.println("Potato mine explosion complete! Hit " + zombiesHit + " zombies in range.");
    }

    private void checkSpikeweedDamage(float delta) {
        for (Plant plant : plants) {
            if (plant instanceof Spikeweed) {
                Spikeweed spike = (Spikeweed) plant;

                // Check if it's time to deal damage
                if (!spike.shouldDealDamage(delta)) continue;

                int spikeRow = spike.getRow();
                int spikeCol = spike.getCol();

                // Calculate spike's position range
                float spikeLeft = Constants.GRID_OFFSET_X + spikeCol * Constants.CELL_WIDTH;
                float spikeRight = spikeLeft + Constants.CELL_WIDTH;

                // Check all zombies
                for (Zombie zombie : zombies) {
                    if (!zombie.isAlive() || zombie.getState() == Zombie.ZombieState.DYING) continue;
                    if (zombie.getRow() != spikeRow) continue;

                    float zombieX = zombie.getX();

                    // Check if zombie is on the spike's cell
                    if (zombieX >= spikeLeft && zombieX <= spikeRight) {
                        zombie.takeDamage(spike.getDamage());
                        System.out.println("Spikeweed damages zombie! Damage: " + spike.getDamage() + ", Remaining HP: " + zombie.getHealth());
                    }
                }
            }
        }
    }

}