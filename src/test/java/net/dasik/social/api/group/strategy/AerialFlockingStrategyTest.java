// Copyright (C) 2026 Dasik (Rifaditya) | GNU GPLv3
package net.dasik.social.api.group.strategy;

import net.dasik.social.api.group.FlockType;
import net.dasik.social.api.group.GroupMember;
import net.dasik.social.api.test.DasikContractVerifier;
import net.dasik.social.core.group.FlockState;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import sun.misc.Unsafe;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

public class AerialFlockingStrategyTest {

    private static final String COLLISION_SHAPE_DESCRIPTOR =
            "(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/phys/shapes/VoxelShape;";

    private static Unsafe unsafe;

    static {
        try {
            SharedConstants.tryDetectVersion();
            Bootstrap.bootStrap();
        } catch (Throwable ignored) {
        }
    }

    @BeforeAll
    public static void setUpAll() {
        try {
            Field f = Unsafe.class.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            unsafe = (Unsafe) f.get(null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to acquire Unsafe", e);
        }
    }

    private static void setField(Class<?> clazz, Object target, String fieldName, Object value) {
        try {
            Field field = clazz.getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field " + fieldName + " on " + clazz.getSimpleName(), e);
        }
    }

    public static class StubServerLevel extends ServerLevel {
        private Map<BlockPos, BlockState> blocks;

        protected StubServerLevel() {
            super(null, null, null, null, null, null, false, 0L, null, false);
        }

        public void setBlock(BlockPos pos, BlockState state) {
            this.blocks.put(pos.immutable(), state);
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return this.blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState());
        }

        @Override
        public <T extends Entity> List<T> getEntitiesOfClass(Class<T> baseClass, AABB bb, Predicate<? super T> selector) {
            return List.of();
        }
    }

    public static class StubFlockingMob extends Zombie implements GroupMember {
        private LivingEntity leader;
        private FlockState flockState;

        protected StubFlockingMob() {
            super(null, null);
        }

        @Override
        public boolean isAlive() {
            return true;
        }

        @Override
        public BlockPos blockPosition() {
            Vec3 pos = this.position();
            return pos != null ? BlockPos.containing(pos.x, pos.y, pos.z) : BlockPos.ZERO;
        }

        @Override
        public LivingEntity getLeader() {
            return this.leader;
        }

        @Override
        public void setLeader(LivingEntity leader) {
            this.leader = leader;
        }

        @Override
        public boolean hasLeader() {
            return this.leader != null;
        }

        @Override
        public FlockType getFlockType() {
            return FlockType.AERIAL;
        }

        @Override
        public int getGroupSize() {
            return 2;
        }

        @Override
        public FlockState getFlockState() {
            return this.flockState;
        }

        @Override
        public void setFlockState(FlockState state) {
            this.flockState = state;
        }
    }

    private static StubServerLevel createStubLevel() {
        try {
            StubServerLevel level = (StubServerLevel) unsafe.allocateInstance(StubServerLevel.class);
            setField(StubServerLevel.class, level, "blocks", new HashMap<BlockPos, BlockState>());
            setField(Level.class, level, "random", RandomSource.create());
            return level;
        } catch (Exception e) {
            throw new RuntimeException("Failed to allocate StubServerLevel", e);
        }
    }

    private static StubFlockingMob createStubMob(StubServerLevel level, Vec3 pos, Vec3 vel) {
        try {
            StubFlockingMob mob = (StubFlockingMob) unsafe.allocateInstance(StubFlockingMob.class);
            setField(MobFallbackHolder.MOB_CLASS, mob, "pathfindingMalus", new EnumMap<PathType, Float>(PathType.class));
            setField(Entity.class, mob, "type", EntityTypes.ZOMBIE);
            setField(Entity.class, mob, "uuid", UUID.randomUUID());
            setField(Entity.class, mob, "position", pos);
            setField(Entity.class, mob, "deltaMovement", vel);
            setField(Entity.class, mob, "bb", new AABB(pos.x - 0.3, pos.y, pos.z - 0.3, pos.x + 0.3, pos.y + 0.9, pos.z + 0.3));
            setField(Entity.class, mob, "level", level);
            setField(Entity.class, mob, "random", RandomSource.create());
            return mob;
        } catch (Exception e) {
            throw new RuntimeException("Failed to allocate StubFlockingMob", e);
        }
    }

    private static final class MobFallbackHolder {
        private static final Class<?> MOB_CLASS = net.minecraft.world.entity.Mob.class;
    }

    private static StubFlockingMob createConfiguredLeader(StubServerLevel level, Vec3 pos) {
        StubFlockingMob leader = createStubMob(level, pos, Vec3.ZERO);
        FlockState state = new FlockState();
        state.setCenterOfMass(pos);
        state.setAverageVelocity(Vec3.ZERO);
        state.setMemberCount(2);
        leader.setFlockState(state);
        return leader;
    }

    @Test
    @DisplayName("Pillar 5: Verify AerialFlockingStrategy bytecode purges blocksMotion() and invokes getCollisionShape()")
    public void testBytecodeContractPurgesBlocksMotion() throws Exception {
        byte[] classBytes;
        try (InputStream is = AerialFlockingStrategy.class.getResourceAsStream("AerialFlockingStrategy.class")) {
            if (is != null) {
                classBytes = is.readAllBytes();
            } else {
                try (InputStream isLoader = AerialFlockingStrategy.class.getClassLoader()
                        .getResourceAsStream("net/dasik/social/api/group/strategy/AerialFlockingStrategy.class")) {
                    assertNotNull(isLoader, "AerialFlockingStrategy.class must be resolvable via ClassLoader");
                    classBytes = isLoader.readAllBytes();
                }
            }
        }

        Set<String> utf8Constants = DasikContractVerifier.extractUtf8Constants(classBytes);
        assertFalse(utf8Constants.isEmpty(), "Constant pool of AerialFlockingStrategy must not be empty");
        assertFalse(utf8Constants.contains("blocksMotion"),
                "AerialFlockingStrategy constant pool must NOT reference deleted BlockState.blocksMotion()");
        assertTrue(utf8Constants.contains("getCollisionShape"),
                "AerialFlockingStrategy constant pool must reference getCollisionShape");
        assertTrue(utf8Constants.contains(COLLISION_SHAPE_DESCRIPTOR),
                "AerialFlockingStrategy constant pool must reference getCollisionShape descriptor: " + COLLISION_SHAPE_DESCRIPTOR);

        ClassReader cr = new ClassReader(classBytes);
        boolean[] blocksMotionInvoked = new boolean[1];
        int[] collisionShapeCalls = new int[1];

        cr.accept(new ClassVisitor(Opcodes.ASM9) {
            @Override
            public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                return new MethodVisitor(Opcodes.ASM9) {
                    @Override
                    public void visitMethodInsn(int opcode, String owner, String methodName, String methodDesc, boolean isInterface) {
                        if ("blocksMotion".equals(methodName)) {
                            blocksMotionInvoked[0] = true;
                        }
                        if ("getCollisionShape".equals(methodName) && COLLISION_SHAPE_DESCRIPTOR.equals(methodDesc)) {
                            collisionShapeCalls[0]++;
                        }
                    }
                };
            }
        }, 0);

        assertFalse(blocksMotionInvoked[0],
                "AerialFlockingStrategy bytecode must strictly NOT invoke BlockState.blocksMotion()");
        assertEquals(2, collisionShapeCalls[0],
                "AerialFlockingStrategy bytecode must invoke getCollisionShape(BlockGetter, BlockPos) twice (below & above)");
    }

    @Test
    @DisplayName("Pillar 4: Behavioral obstacle avoidance uses collision shapes for floor (+0.1), ceiling (-0.1), and air/short grass (0.0)")
    public void testBehavioralObstacleAvoidanceWithCollisionShapes() {
        AerialFlockingStrategy strategy = new AerialFlockingStrategy();
        GroupParameters params = new GroupParameters(3.0f, 1.0f, 0.4f, false, 144.0f, 6.0f, 2.0f, 0.05f, 0.05f, 0.1f);
        Vec3 origin = new Vec3(0.5, 64.5, 0.5);
        BlockPos batPos = BlockPos.containing(origin);

        // 1. Solid stone floor below -> +0.1 Y nudge
        StubServerLevel floorLevel = createStubLevel();
        floorLevel.setBlock(batPos.below(), Blocks.STONE.defaultBlockState());
        StubFlockingMob floorBat = createStubMob(floorLevel, origin, Vec3.ZERO);
        StubFlockingMob floorLeader = createConfiguredLeader(floorLevel, origin);
        strategy.execute(floorBat, floorLeader, params);
        assertEquals(0.1, floorBat.getDeltaMovement().y, 1e-6,
                "Solid stone below should nudge flying entity upward by +0.1 Y");

        // 2. Solid stone ceiling above -> -0.1 Y nudge
        StubServerLevel ceilingLevel = createStubLevel();
        ceilingLevel.setBlock(batPos.above(), Blocks.STONE.defaultBlockState());
        StubFlockingMob ceilingBat = createStubMob(ceilingLevel, origin, Vec3.ZERO);
        StubFlockingMob ceilingLeader = createConfiguredLeader(ceilingLevel, origin);
        strategy.execute(ceilingBat, ceilingLeader, params);
        assertEquals(-0.1, ceilingBat.getDeltaMovement().y, 1e-6,
                "Solid stone above should nudge flying entity downward by -0.1 Y");

        // 3. Air above and below -> 0.0 Y nudge
        StubServerLevel airLevel = createStubLevel();
        StubFlockingMob airBat = createStubMob(airLevel, origin, Vec3.ZERO);
        StubFlockingMob airLeader = createConfiguredLeader(airLevel, origin);
        strategy.execute(airBat, airLeader, params);
        assertEquals(0.0, airBat.getDeltaMovement().y, 1e-6,
                "Air above and below must produce 0.0 Y nudge");

        // 4. Short grass (non-colliding foliage) below and above -> 0.0 Y nudge
        StubServerLevel grassLevel = createStubLevel();
        grassLevel.setBlock(batPos.below(), Blocks.SHORT_GRASS.defaultBlockState());
        grassLevel.setBlock(batPos.above(), Blocks.SHORT_GRASS.defaultBlockState());
        StubFlockingMob grassBat = createStubMob(grassLevel, origin, Vec3.ZERO);
        StubFlockingMob grassLeader = createConfiguredLeader(grassLevel, origin);
        strategy.execute(grassBat, grassLeader, params);
        assertEquals(0.0, grassBat.getDeltaMovement().y, 1e-6,
                "Non-colliding short grass must produce 0.0 Y nudge");
    }

    @Test
    @DisplayName("Pillar 1 & 2: Randomized fuzz and concurrent executions produce zero exceptions or NaN velocities")
    public void testFuzzAndConcurrencySafety() throws Exception {
        AerialFlockingStrategy strategy = new AerialFlockingStrategy();
        Random random = new Random(0xDA51C);
        BlockState[] palette = {
                Blocks.AIR.defaultBlockState(),
                Blocks.STONE.defaultBlockState(),
                Blocks.SHORT_GRASS.defaultBlockState(),
                Blocks.OAK_SLAB.defaultBlockState()
        };

        // Pillar 1: Randomized fuzzing
        for (int i = 0; i < 1_000; i++) {
            StubServerLevel level = createStubLevel();
            Vec3 batVec = new Vec3(
                    (random.nextDouble() - 0.5) * 500.0,
                    random.nextDouble() * 256.0,
                    (random.nextDouble() - 0.5) * 500.0
            );
            BlockPos batBlock = BlockPos.containing(batVec);
            level.setBlock(batBlock.below(), palette[random.nextInt(palette.length)]);
            level.setBlock(batBlock.above(), palette[random.nextInt(palette.length)]);

            Vec3 initVel = new Vec3(
                    (random.nextDouble() - 0.5) * 2.0,
                    (random.nextDouble() - 0.5) * 2.0,
                    (random.nextDouble() - 0.5) * 2.0
            );
            StubFlockingMob bat = createStubMob(level, batVec, initVel);
            StubFlockingMob leader = createConfiguredLeader(level, batVec.add(1.0, 0.0, 1.0));
            GroupParameters params = new GroupParameters(
                    0.5f + random.nextFloat() * 5.0f,
                    0.5f + random.nextFloat() * 3.0f,
                    0.2f + random.nextFloat() * 1.5f,
                    false,
                    144.0f,
                    6.0f,
                    2.0f,
                    random.nextFloat() * 0.2f,
                    random.nextFloat() * 0.2f,
                    random.nextFloat() * 0.2f
            );

            assertDoesNotThrow(() -> strategy.execute(bat, leader, params));
            Vec3 out = bat.getDeltaMovement();
            assertFalse(Double.isNaN(out.x) || Double.isNaN(out.y) || Double.isNaN(out.z),
                    "Velocity must never contain NaN at iteration " + i);
        }

        // Pillar 2: Concurrent multi-threaded execution
        int threads = 8;
        int perThread = 200;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            final int threadId = t;
            futures.add(pool.submit(() -> {
                startGate.await();
                StubServerLevel level = createStubLevel();
                Vec3 pos = new Vec3(threadId * 4.0, 80.0, threadId * 4.0);
                BlockPos bp = BlockPos.containing(pos);
                level.setBlock(bp.below(), Blocks.STONE.defaultBlockState());
                level.setBlock(bp.above(), Blocks.AIR.defaultBlockState());
                StubFlockingMob leader = createConfiguredLeader(level, pos);

                for (int j = 0; j < perThread; j++) {
                    StubFlockingMob bat = createStubMob(level, pos, Vec3.ZERO);
                    strategy.execute(bat, leader, new GroupParameters(3.0f, 1.0f, 0.4f, false, 144.0f, 6.0f, 2.0f, 0.05f, 0.05f, 0.1f));
                    Vec3 v = bat.getDeltaMovement();
                    assertFalse(Double.isNaN(v.x) || Double.isNaN(v.y) || Double.isNaN(v.z));
                    assertEquals(0.1, v.y, 1e-6);
                }
                return null;
            }));
        }

        startGate.countDown();
        try {
            for (Future<?> f : futures) {
                f.get(30, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
