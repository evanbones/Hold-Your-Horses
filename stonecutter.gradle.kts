plugins {
    id("dev.kikugie.stonecutter")
    id("net.neoforged.moddev") version "2.0.147" apply false
    id("me.modmuss50.mod-publish-plugin") version "2.2.0" apply false
}

stonecutter active "1.21.1-fabric"

stonecutter parameters {
    val loader = node.metadata.project.substringAfterLast('-')
    constants.match(loader, "fabric", "neoforge")
    constants["everycomp"] = eval(node.metadata.version, "<26.2")

    fun rename(from: String, to: String) = listOf("\\b$from\\b", to, "\\b$to\\b", from)
    replacements {
        regex(eval(node.metadata.version, ">=26.1")) {
            for ((a, b) in listOf(
                "ResourceLocation" to "Identifier",
                "FabricDataOutput" to "FabricPackOutput",
                "FabricTagProvider" to "FabricTagsProvider",
                "BlockTagProvider" to "BlockTagsProvider",
                "ItemTagProvider" to "ItemTagsProvider",
                "isControlledByLocalInstance" to "isLocalInstanceAuthoritative",
                "moveTo" to "snapTo",
            )) {
                val (p1, r1, p2, r2) = rename(a, b)
                replace(p1, r1, p2, r2)
            }
            replace("animal([./])horse\\b", "animal$1equine", "animal([./])equine\\b", "animal$1horse")
            replace("animal\\.WaterAnimal\\b", "animal.fish.WaterAnimal", "animal\\.fish\\.WaterAnimal\\b", "animal.WaterAnimal")
            replace("level\\.GameRules\\b", "level.gamerules.GameRules", "level\\.gamerules\\.GameRules\\b", "level.GameRules")
        }
        regex(eval(node.metadata.version, ">=26.3")) {
            replace("poseStack\\.mulPose\\(", "poseStack.rotate(", "poseStack\\.rotate\\(", "poseStack.mulPose(")
        }
    }
}

stonecutter tasks {
    order("publishModrinth")
    order("publishCurseforge")
}

for (version in stonecutter.versions.map { it.version }.distinct()) tasks.register("publish$version") {
    group = "publishing"
    dependsOn(stonecutter.tasks.named("publishMods") { metadata.version == version })
}
