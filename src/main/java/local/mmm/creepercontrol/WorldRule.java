package local.mmm.creepercontrol;

record WorldRule(
        boolean protectBlocks,
        boolean cancelExplosion,
        boolean preventFire,
        boolean preventPlayerDamage,
        boolean preventMonsterDamage,
        boolean preventPassiveMobDamage,
        boolean preventValuableNpcDamage,
        boolean preventEndermanBlockChange
) {
}
