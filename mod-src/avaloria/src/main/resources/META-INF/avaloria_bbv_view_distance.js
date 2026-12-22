var Opcodes = Java.type('org.objectweb.asm.Opcodes');
var MethodInsnNode = Java.type('org.objectweb.asm.tree.MethodInsnNode');
var ASMAPI = Java.type('net.minecraftforge.coremod.api.ASMAPI');

var minecraft = 'net/minecraft/client/Minecraft';
var gameRenderer = 'net/minecraft/client/renderer/GameRenderer';
var distanceHelper = 'io/github/soldierdonkey2/avaloria/compat/BbvViewDistance';
var getInstance = ASMAPI.mapMethod('m_91087_');
var rendererField = ASMAPI.mapField('f_91063_');
var getRenderDistance = ASMAPI.mapMethod('m_109152_');

function distanceTransformer(procedure, helperMethod) {
    return {
        target: { type: 'CLASS', name: 'net.mcreator.bbv.procedures.' + procedure },
        transformer: function (target) {
            var patched = 0;
            for (var it = target.methods.iterator(); it.hasNext();) {
                var instructions = it.next().instructions;
                var nodes = instructions.toArray();
                for (var i = 0; i + 2 < nodes.length; i++) {
                    var instance = nodes[i];
                    var renderer = nodes[i + 1];
                    var distance = nodes[i + 2];
                    // Match Minecraft.getInstance().gameRenderer.getRenderDistance() from BBV 2.03.
                    if (instance.getOpcode() !== Opcodes.INVOKESTATIC || instance.owner !== minecraft ||
                        instance.name !== getInstance || instance.desc !== '()L' + minecraft + ';' ||
                        renderer.getOpcode() !== Opcodes.GETFIELD || renderer.owner !== minecraft ||
                        renderer.name !== rendererField || renderer.desc !== 'L' + gameRenderer + ';' ||
                        distance.getOpcode() !== Opcodes.INVOKEVIRTUAL || distance.owner !== gameRenderer ||
                        distance.name !== getRenderDistance || distance.desc !== '()F') {
                        continue;
                    }
                    instructions.set(instance, new MethodInsnNode(
                        Opcodes.INVOKESTATIC, distanceHelper, helperMethod, '()F', false));
                    instructions.remove(renderer);
                    instructions.remove(distance);
                    patched++;
                    i += 2;
                }
            }
            ASMAPI.log(patched === 0 ? 'WARN' : 'INFO',
                'Avaloria BBV compatibility: patched ' + patched + ' distance reads in ' + procedure);
            return target;
        }
    };
}

function initializeCoreMod() {
    return {
        dragonCleanup: distanceTransformer('DeleteotheroverworlddragonsProcedure', 'dragonCleanup'),
        endTransition: distanceTransformer('EndtpProcedure', 'endTransition')
    };
}
