package com.shritechkit.magiccoloring.data.catalog

import com.shritechkit.magiccoloring.data.model.RegionShape
import com.shritechkit.magiccoloring.data.model.VectorIllustration
import com.shritechkit.magiccoloring.data.model.VectorRegion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object VectorIllustrationLibrary {

    fun getIllustration(templateId: String, variantSeed: Int = 0): VectorIllustration {
        val base = when (templateId) {
            "butterfly" -> buildButterfly()
            "unicorn" -> buildUnicorn()
            "flower" -> buildFlower()
            "dinosaur" -> buildDinosaur()
            "rocket" -> buildRocket()
            "fish" -> buildFish()
            "sun" -> buildSun()
            "rainbow" -> buildRainbow()
            "cat" -> buildCat()
            "puppy" -> buildPuppy()
            "castle" -> buildCastle()
            "cupcake" -> buildCupcake()
            "car" -> buildCar()
            "train" -> buildTrain()
            "sailboat" -> buildSailboat()
            "octopus" -> buildOctopus()
            "whale" -> buildWhale()
            "ladybug" -> buildLadybug()
            "bee" -> buildBee()
            "icecream" -> buildIceCream()
            "house" -> buildHouse()
            "monster" -> buildMonster()
            "planet_ufo" -> buildPlanetUfo()
            "festive_tree" -> buildFestiveTree()
            else -> buildButterfly()
        }

        if (variantSeed <= 0) return base

        // Add charming, clean background/accessory fillable regions per variant
        val extras = mutableListOf<VectorRegion>()
        when (variantSeed % 5) {
            1 -> {
                extras.add(VectorRegion("var_star_1", "Magic Star", RegionShape.Star(0.14f, 0.16f, 0.065f, 0.03f), "star"))
                extras.add(VectorRegion("var_star_2", "Little Star", RegionShape.Star(0.86f, 0.18f, 0.055f, 0.025f), "star"))
            }
            2 -> {
                extras.add(VectorRegion("var_heart_1", "Sweet Heart", RegionShape.Heart(0.16f, 0.18f, 0.06f), "accent"))
                extras.add(VectorRegion("var_heart_2", "Mini Heart", RegionShape.Heart(0.84f, 0.18f, 0.05f), "accent"))
            }
            3 -> {
                extras.add(VectorRegion("var_cloud_1", "Fluffy Cloud", RegionShape.Cloud(0.19f, 0.15f, 0.18f, 0.09f), "cloud"))
                extras.add(VectorRegion("var_cloud_2", "Soft Cloud", RegionShape.Cloud(0.81f, 0.16f, 0.16f, 0.08f), "cloud"))
            }
            4 -> {
                extras.add(VectorRegion("var_sun_mini", "Corner Sun", RegionShape.Oval(0.86f, 0.14f, 0.065f, 0.065f), "ray"))
                extras.add(VectorRegion("var_star_mini", "Sparkle", RegionShape.Star(0.14f, 0.84f, 0.055f, 0.026f), "star"))
            }
            else -> {
                extras.add(VectorRegion("var_dot_1", "Magic Bubble", RegionShape.Oval(0.14f, 0.22f, 0.045f, 0.045f), "bubble"))
                extras.add(VectorRegion("var_dot_2", "Little Bubble", RegionShape.Oval(0.86f, 0.24f, 0.04f, 0.04f), "bubble"))
                extras.add(VectorRegion("var_star_3", "Corner Star", RegionShape.Star(0.85f, 0.84f, 0.05f, 0.024f), "star"))
            }
        }
        return base.copy(regions = extras + base.regions)
    }

    private fun buildButterfly(): VectorIllustration = VectorIllustration(
        templateId = "butterfly",
        regions = listOf(
            // Upper & lower wings
            VectorRegion("bf_lw_top", "Left Upper Wing", RegionShape.Oval(0.30f, 0.38f, 0.20f, 0.15f, -22f), "left_wing"),
            VectorRegion("bf_rw_top", "Right Upper Wing", RegionShape.Oval(0.70f, 0.38f, 0.20f, 0.15f, 22f), "right_wing"),
            VectorRegion("bf_lw_bot", "Left Lower Wing", RegionShape.Oval(0.34f, 0.62f, 0.15f, 0.13f, 20f), "left_wing"),
            VectorRegion("bf_rw_bot", "Right Lower Wing", RegionShape.Oval(0.66f, 0.62f, 0.15f, 0.13f, -20f), "right_wing"),
            // Wing decorative spots
            VectorRegion("bf_l_spot1", "Left Wing Spot", RegionShape.Oval(0.27f, 0.36f, 0.065f, 0.055f), "left_wing"),
            VectorRegion("bf_r_spot1", "Right Wing Spot", RegionShape.Oval(0.73f, 0.36f, 0.065f, 0.055f), "right_wing"),
            VectorRegion("bf_l_spot2", "Left Lower Heart", RegionShape.Heart(0.34f, 0.62f, 0.045f), "left_wing"),
            VectorRegion("bf_r_spot2", "Right Lower Heart", RegionShape.Heart(0.66f, 0.62f, 0.045f), "right_wing"),
            // Body and head
            VectorRegion("bf_body", "Butterfly Body", RegionShape.Oval(0.50f, 0.54f, 0.055f, 0.19f), "body"),
            VectorRegion("bf_head", "Butterfly Head", RegionShape.Oval(0.50f, 0.30f, 0.072f, 0.068f), "body"),
            VectorRegion("bf_eye_l", "Left Eye", RegionShape.Oval(0.475f, 0.295f, 0.014f, 0.016f), "eye", 0xFF39344B, true),
            VectorRegion("bf_eye_r", "Right Eye", RegionShape.Oval(0.525f, 0.295f, 0.014f, 0.016f), "eye", 0xFF39344B, true),
            // Antenna tips
            VectorRegion("bf_ant_l", "Left Antenna Tip", RegionShape.Oval(0.41f, 0.17f, 0.025f, 0.025f), "body"),
            VectorRegion("bf_ant_r", "Right Antenna Tip", RegionShape.Oval(0.59f, 0.17f, 0.025f, 0.025f), "body")
        ),
        decorativeStrokes = listOf(
            listOf(0.47f to 0.24f, 0.44f to 0.20f, 0.41f to 0.17f),
            listOf(0.53f to 0.24f, 0.56f to 0.20f, 0.59f to 0.17f),
            listOf(0.475f to 0.33f, 0.50f to 0.348f, 0.525f to 0.33f)
        )
    )

    private fun buildUnicorn(): VectorIllustration = VectorIllustration(
        templateId = "unicorn",
        regions = listOf(
            // Fluffy tail
            VectorRegion("uni_tail_1", "Tail Top", RegionShape.Oval(0.20f, 0.56f, 0.09f, 0.055f, -30f), "tail"),
            VectorRegion("uni_tail_2", "Tail Bottom", RegionShape.Oval(0.18f, 0.64f, 0.085f, 0.05f, -15f), "tail"),
            // Legs
            VectorRegion("uni_leg_bl", "Back Leg", RegionShape.RoundedRect(0.28f, 0.66f, 0.36f, 0.86f, 0.03f), "body"),
            VectorRegion("uni_leg_fl", "Front Leg", RegionShape.RoundedRect(0.50f, 0.66f, 0.58f, 0.86f, 0.03f), "body"),
            VectorRegion("uni_hoof_b", "Back Hoof", RegionShape.RoundedRect(0.28f, 0.80f, 0.36f, 0.86f, 0.02f), "body"),
            VectorRegion("uni_hoof_f", "Front Hoof", RegionShape.RoundedRect(0.50f, 0.80f, 0.58f, 0.86f, 0.02f), "body"),
            // Body & Neck
            VectorRegion("uni_body", "Unicorn Body", RegionShape.Oval(0.43f, 0.60f, 0.19f, 0.14f), "body"),
            VectorRegion("uni_star", "Magic Star Mark", RegionShape.Star(0.38f, 0.60f, 0.055f, 0.026f), "star"),
            VectorRegion("uni_neck", "Neck", RegionShape.RoundedRect(0.49f, 0.36f, 0.63f, 0.58f, 0.05f), "body"),
            // Flowing Mane
            VectorRegion("uni_mane_1", "Mane Wave 1", RegionShape.Oval(0.49f, 0.36f, 0.07f, 0.05f, -20f), "mane"),
            VectorRegion("uni_mane_2", "Mane Wave 2", RegionShape.Oval(0.47f, 0.44f, 0.075f, 0.05f, -15f), "mane"),
            VectorRegion("uni_mane_3", "Mane Wave 3", RegionShape.Oval(0.46f, 0.52f, 0.07f, 0.048f, -10f), "mane"),
            // Magic Horn
            VectorRegion("uni_horn", "Magic Horn", RegionShape.Polygon(listOf(0.67f to 0.25f, 0.78f to 0.11f, 0.73f to 0.29f)), "horn"),
            // Ear
            VectorRegion("uni_ear", "Ear", RegionShape.Polygon(listOf(0.56f to 0.27f, 0.60f to 0.16f, 0.65f to 0.26f)), "body"),
            // Head & Snout
            VectorRegion("uni_head", "Head", RegionShape.Oval(0.66f, 0.35f, 0.13f, 0.11f), "body"),
            VectorRegion("uni_snout", "Snout", RegionShape.Oval(0.76f, 0.39f, 0.075f, 0.06f), "body"),
            VectorRegion("uni_eye", "Unicorn Eye", RegionShape.Oval(0.67f, 0.33f, 0.018f, 0.022f), "eye", 0xFF39344B, true),
            VectorRegion("uni_cheek", "Rosy Cheek", RegionShape.Oval(0.70f, 0.38f, 0.026f, 0.018f), "body")
        ),
        decorativeStrokes = listOf(
            listOf(0.74f to 0.42f, 0.77f to 0.435f, 0.80f to 0.415f)
        )
    )

    private fun buildFlower(): VectorIllustration {
        val regions = mutableListOf<VectorRegion>()
        // Stem & ground
        regions.add(VectorRegion("fl_ground", "Garden Hill", RegionShape.Oval(0.50f, 0.89f, 0.36f, 0.08f), "body"))
        regions.add(VectorRegion("fl_stem", "Flower Stem", RegionShape.RoundedRect(0.475f, 0.48f, 0.525f, 0.85f, 0.02f), "body"))
        regions.add(VectorRegion("fl_leaf_l", "Left Leaf", RegionShape.Oval(0.36f, 0.71f, 0.12f, 0.055f, -25f), "leaf"))
        regions.add(VectorRegion("fl_leaf_r", "Right Leaf", RegionShape.Oval(0.64f, 0.67f, 0.12f, 0.055f, 25f), "leaf"))
        // 8 big bloom petals around center (0.50, 0.38)
        val cx = 0.50f
        val cy = 0.38f
        val dist = 0.165f
        for (i in 0 until 8) {
            val angleDeg = i * 45f
            val rad = angleDeg * PI / 180.0
            val px = cx + (cos(rad) * dist).toFloat()
            val py = cy + (sin(rad) * dist).toFloat()
            regions.add(
                VectorRegion(
                    id = "fl_petal_$i",
                    label = "Petal ${i + 1}",
                    shape = RegionShape.Oval(px, py, 0.095f, 0.072f, angleDeg),
                    partGroup = "petal"
                )
            )
        }
        // Smiling flower center
        regions.add(VectorRegion("fl_center", "Flower Center", RegionShape.Oval(cx, cy, 0.115f, 0.115f), "body"))
        regions.add(VectorRegion("fl_eye_l", "Left Eye", RegionShape.Oval(0.46f, 0.36f, 0.016f, 0.020f), "eye", 0xFF39344B, true))
        regions.add(VectorRegion("fl_eye_r", "Right Eye", RegionShape.Oval(0.54f, 0.36f, 0.016f, 0.020f), "eye", 0xFF39344B, true))
        return VectorIllustration(
            templateId = "flower",
            regions = regions,
            decorativeStrokes = listOf(
                listOf(0.455f to 0.415f, 0.50f to 0.445f, 0.545f to 0.415f)
            )
        )
    }

    private fun buildDinosaur(): VectorIllustration = VectorIllustration(
        templateId = "dinosaur",
        regions = listOf(
            // Tail
            VectorRegion("dino_tail", "Dino Tail", RegionShape.Polygon(listOf(0.32f to 0.64f, 0.10f to 0.72f, 0.18f to 0.78f, 0.38f to 0.74f)), "tail"),
            // Spikes along back
            VectorRegion("dino_spike_1", "Back Spike 1", RegionShape.Polygon(listOf(0.30f to 0.53f, 0.33f to 0.45f, 0.38f to 0.51f)), "body"),
            VectorRegion("dino_spike_2", "Back Spike 2", RegionShape.Polygon(listOf(0.39f to 0.49f, 0.44f to 0.41f, 0.49f to 0.49f)), "body"),
            VectorRegion("dino_spike_3", "Back Spike 3", RegionShape.Polygon(listOf(0.50f to 0.48f, 0.55f to 0.41f, 0.59f to 0.48f)), "body"),
            // Legs
            VectorRegion("dino_leg_1", "Back Leg", RegionShape.RoundedRect(0.31f, 0.68f, 0.42f, 0.87f, 0.04f), "body"),
            VectorRegion("dino_leg_2", "Front Leg", RegionShape.RoundedRect(0.51f, 0.68f, 0.62f, 0.87f, 0.04f), "body"),
            // Body & Belly
            VectorRegion("dino_body", "Dino Body", RegionShape.Oval(0.47f, 0.62f, 0.21f, 0.15f), "body"),
            VectorRegion("dino_belly", "Dino Belly", RegionShape.Oval(0.49f, 0.68f, 0.13f, 0.075f), "body"),
            // Spots
            VectorRegion("dino_spot_1", "Spot 1", RegionShape.Oval(0.39f, 0.58f, 0.042f, 0.036f), "body"),
            VectorRegion("dino_spot_2", "Spot 2", RegionShape.Oval(0.50f, 0.56f, 0.035f, 0.030f), "body"),
            // Long neck & cute head
            VectorRegion("dino_neck", "Dino Neck", RegionShape.RoundedRect(0.58f, 0.30f, 0.70f, 0.60f, 0.05f), "body"),
            VectorRegion("dino_head", "Dino Head", RegionShape.Oval(0.71f, 0.29f, 0.13f, 0.095f), "body"),
            VectorRegion("dino_eye", "Dino Eye", RegionShape.Oval(0.72f, 0.27f, 0.018f, 0.022f), "eye", 0xFF39344B, true),
            VectorRegion("dino_cheek", "Dino Cheek", RegionShape.Oval(0.76f, 0.31f, 0.024f, 0.017f), "body")
        ),
        decorativeStrokes = listOf(
            listOf(0.72f to 0.34f, 0.77f to 0.355f, 0.82f to 0.33f)
        )
    )

    private fun buildRocket(): VectorIllustration = VectorIllustration(
        templateId = "rocket",
        regions = listOf(
            // Stars in sky
            VectorRegion("rk_star_1", "Space Star 1", RegionShape.Star(0.18f, 0.22f, 0.06f, 0.028f), "star"),
            VectorRegion("rk_star_2", "Space Star 2", RegionShape.Star(0.83f, 0.26f, 0.055f, 0.026f), "star"),
            VectorRegion("rk_planet", "Mini Planet", RegionShape.Oval(0.82f, 0.70f, 0.075f, 0.075f), "star"),
            // Engine flame
            VectorRegion("rk_flame_outer", "Rocket Flame", RegionShape.Polygon(listOf(0.41f to 0.69f, 0.50f to 0.90f, 0.59f to 0.69f)), "flame"),
            VectorRegion("rk_flame_inner", "Inner Flame", RegionShape.Polygon(listOf(0.45f to 0.69f, 0.50f to 0.83f, 0.55f to 0.69f)), "flame"),
            // Fins
            VectorRegion("rk_fin_l", "Left Fin", RegionShape.Polygon(listOf(0.36f to 0.52f, 0.22f to 0.71f, 0.37f to 0.68f)), "body"),
            VectorRegion("rk_fin_r", "Right Fin", RegionShape.Polygon(listOf(0.64f to 0.52f, 0.78f to 0.71f, 0.63f to 0.68f)), "body"),
            // Thruster base
            VectorRegion("rk_base", "Thruster", RegionShape.RoundedRect(0.40f, 0.65f, 0.60f, 0.71f, 0.02f), "body"),
            // Rocket Body & Nose
            VectorRegion("rk_body", "Rocket Body", RegionShape.Oval(0.50f, 0.45f, 0.15f, 0.24f), "body"),
            VectorRegion("rk_nose", "Nose Cone", RegionShape.Polygon(listOf(0.38f to 0.28f, 0.50f to 0.11f, 0.62f to 0.28f)), "body"),
            // Window
            VectorRegion("rk_win_frame", "Window Rim", RegionShape.Oval(0.50f, 0.42f, 0.088f, 0.088f), "body"),
            VectorRegion("rk_win_glass", "Window Glass", RegionShape.Oval(0.50f, 0.42f, 0.062f, 0.062f), "body"),
            // Stripe
            VectorRegion("rk_stripe", "Rocket Stripe", RegionShape.RoundedRect(0.365f, 0.55f, 0.635f, 0.61f, 0.015f), "body")
        )
    )

    private fun buildFish(): VectorIllustration = VectorIllustration(
        templateId = "fish",
        regions = listOf(
            // Bubbles
            VectorRegion("fi_bub_1", "Big Bubble", RegionShape.Oval(0.84f, 0.24f, 0.048f, 0.048f), "bubble"),
            VectorRegion("fi_bub_2", "Medium Bubble", RegionShape.Oval(0.77f, 0.34f, 0.032f, 0.032f), "bubble"),
            VectorRegion("fi_bub_3", "Tiny Bubble", RegionShape.Oval(0.84f, 0.41f, 0.024f, 0.024f), "bubble"),
            // Tail & Fins
            VectorRegion("fi_tail", "Fish Tail", RegionShape.Polygon(listOf(0.28f to 0.52f, 0.10f to 0.34f, 0.15f to 0.52f, 0.10f to 0.70f)), "tail"),
            VectorRegion("fi_fin_top", "Top Fin", RegionShape.Oval(0.48f, 0.30f, 0.13f, 0.065f, -15f), "fin"),
            VectorRegion("fi_fin_bot", "Bottom Fin", RegionShape.Oval(0.46f, 0.73f, 0.10f, 0.055f, 15f), "fin"),
            // Main Body
            VectorRegion("fi_body", "Fish Body", RegionShape.Oval(0.52f, 0.52f, 0.25f, 0.18f), "body"),
            // Stripes
            VectorRegion("fi_stripe_1", "Stripe 1", RegionShape.RoundedRect(0.39f, 0.37f, 0.45f, 0.67f, 0.02f), "body"),
            VectorRegion("fi_stripe_2", "Stripe 2", RegionShape.RoundedRect(0.50f, 0.35f, 0.56f, 0.69f, 0.02f), "body"),
            // Side fin
            VectorRegion("fi_fin_side", "Side Fin", RegionShape.Oval(0.52f, 0.57f, 0.075f, 0.045f, 22f), "fin"),
            // Eye
            VectorRegion("fi_eye_w", "Eye White", RegionShape.Oval(0.66f, 0.47f, 0.042f, 0.042f), "body"),
            VectorRegion("fi_eye_p", "Eye Pupil", RegionShape.Oval(0.67f, 0.47f, 0.020f, 0.022f), "eye", 0xFF39344B, true)
        ),
        decorativeStrokes = listOf(
            listOf(0.67f to 0.57f, 0.72f to 0.585f, 0.75f to 0.56f)
        )
    )

    private fun buildSun(): VectorIllustration {
        val regions = mutableListOf<VectorRegion>()
        val cx = 0.50f
        val cy = 0.46f
        for (i in 0 until 8) {
            val angleDeg = i * 45f
            val rad = angleDeg * PI / 180.0
            val px = cx + (cos(rad) * 0.27f).toFloat()
            val py = cy + (sin(rad) * 0.27f).toFloat()
            regions.add(
                VectorRegion("sun_ray_$i", "Sun Ray ${i + 1}", RegionShape.Oval(px, py, 0.085f, 0.045f, angleDeg), "ray")
            )
        }
        regions.add(VectorRegion("sun_core", "Smiling Sun", RegionShape.Oval(cx, cy, 0.18f, 0.18f), "body"))
        regions.add(VectorRegion("sun_eye_l", "Left Eye", RegionShape.Oval(0.44f, 0.43f, 0.018f, 0.024f), "eye", 0xFF39344B, true))
        regions.add(VectorRegion("sun_eye_r", "Right Eye", RegionShape.Oval(0.56f, 0.43f, 0.018f, 0.024f), "eye", 0xFF39344B, true))
        regions.add(VectorRegion("sun_cheek_l", "Left Cheek", RegionShape.Oval(0.39f, 0.48f, 0.032f, 0.020f), "body"))
        regions.add(VectorRegion("sun_cheek_r", "Right Cheek", RegionShape.Oval(0.61f, 0.48f, 0.032f, 0.020f), "body"))
        regions.add(VectorRegion("sun_cloud_l", "Left Cloud", RegionShape.Cloud(0.24f, 0.78f, 0.28f, 0.14f), "cloud"))
        regions.add(VectorRegion("sun_cloud_r", "Right Cloud", RegionShape.Cloud(0.76f, 0.76f, 0.26f, 0.13f), "cloud"))
        return VectorIllustration(
            templateId = "sun",
            regions = regions,
            decorativeStrokes = listOf(
                listOf(0.43f to 0.51f, 0.50f to 0.56f, 0.57f to 0.51f)
            )
        )
    }

    private fun buildRainbow(): VectorIllustration = VectorIllustration(
        templateId = "rainbow",
        regions = listOf(
            VectorRegion("rb_star_1", "Star 1", RegionShape.Star(0.18f, 0.20f, 0.06f, 0.028f), "star"),
            VectorRegion("rb_star_2", "Star 2", RegionShape.Star(0.82f, 0.20f, 0.06f, 0.028f), "star"),
            VectorRegion("rb_star_3", "Center Star", RegionShape.Star(0.50f, 0.14f, 0.055f, 0.026f), "star"),
            VectorRegion("rb_band_1", "Outer Rainbow Band", RegionShape.ArcBand(0.50f, 0.68f, 0.40f, 0.34f), "rainbow"),
            VectorRegion("rb_band_2", "Second Rainbow Band", RegionShape.ArcBand(0.50f, 0.68f, 0.34f, 0.28f), "rainbow"),
            VectorRegion("rb_band_3", "Third Rainbow Band", RegionShape.ArcBand(0.50f, 0.68f, 0.28f, 0.22f), "rainbow"),
            VectorRegion("rb_band_4", "Fourth Rainbow Band", RegionShape.ArcBand(0.50f, 0.68f, 0.22f, 0.16f), "rainbow"),
            VectorRegion("rb_band_5", "Inner Rainbow Band", RegionShape.ArcBand(0.50f, 0.68f, 0.16f, 0.10f), "rainbow"),
            VectorRegion("rb_cloud_l", "Left Cloud", RegionShape.Cloud(0.22f, 0.72f, 0.28f, 0.15f), "cloud"),
            VectorRegion("rb_cloud_r", "Right Cloud", RegionShape.Cloud(0.78f, 0.72f, 0.28f, 0.15f), "cloud")
        )
    )

    private fun buildCat(): VectorIllustration = VectorIllustration(
        templateId = "cat",
        regions = listOf(
            VectorRegion("cat_tail", "Curly Tail", RegionShape.Oval(0.74f, 0.69f, 0.12f, 0.048f, -35f), "tail"),
            VectorRegion("cat_ear_l", "Left Ear", RegionShape.Polygon(listOf(0.32f to 0.30f, 0.31f to 0.14f, 0.44f to 0.24f)), "body"),
            VectorRegion("cat_ear_r", "Right Ear", RegionShape.Polygon(listOf(0.68f to 0.30f, 0.69f to 0.14f, 0.56f to 0.24f)), "body"),
            VectorRegion("cat_iear_l", "Left Inner Ear", RegionShape.Polygon(listOf(0.34f to 0.27f, 0.34f to 0.18f, 0.41f to 0.24f)), "body"),
            VectorRegion("cat_iear_r", "Right Inner Ear", RegionShape.Polygon(listOf(0.66f to 0.27f, 0.66f to 0.18f, 0.59f to 0.24f)), "body"),
            VectorRegion("cat_body", "Kitty Body", RegionShape.Oval(0.50f, 0.67f, 0.19f, 0.18f), "body"),
            VectorRegion("cat_belly", "Belly Patch", RegionShape.Oval(0.50f, 0.70f, 0.11f, 0.12f), "body"),
            VectorRegion("cat_collar", "Collar", RegionShape.RoundedRect(0.37f, 0.49f, 0.63f, 0.54f, 0.02f), "body"),
            VectorRegion("cat_bell", "Bell", RegionShape.Oval(0.50f, 0.55f, 0.032f, 0.032f), "star"),
            VectorRegion("cat_head", "Kitty Head", RegionShape.Oval(0.50f, 0.36f, 0.19f, 0.15f), "body"),
            VectorRegion("cat_eye_l", "Left Eye", RegionShape.Oval(0.43f, 0.34f, 0.020f, 0.025f), "eye", 0xFF39344B, true),
            VectorRegion("cat_eye_r", "Right Eye", RegionShape.Oval(0.57f, 0.34f, 0.020f, 0.025f), "eye", 0xFF39344B, true),
            VectorRegion("cat_nose", "Pink Nose", RegionShape.Polygon(listOf(0.48f to 0.38f, 0.52f to 0.38f, 0.50f to 0.41f)), "body"),
            VectorRegion("cat_paw_l", "Left Paw", RegionShape.Oval(0.41f, 0.83f, 0.065f, 0.045f), "body"),
            VectorRegion("cat_paw_r", "Right Paw", RegionShape.Oval(0.59f, 0.83f, 0.065f, 0.045f), "body")
        ),
        decorativeStrokes = listOf(
            listOf(0.34f to 0.38f, 0.24f to 0.36f),
            listOf(0.34f to 0.41f, 0.24f to 0.42f),
            listOf(0.66f to 0.38f, 0.76f to 0.36f),
            listOf(0.66f to 0.41f, 0.76f to 0.42f),
            listOf(0.47f to 0.43f, 0.50f to 0.445f, 0.53f to 0.43f)
        )
    )

    private fun buildPuppy(): VectorIllustration = VectorIllustration(
        templateId = "puppy",
        regions = listOf(
            VectorRegion("pup_tail", "Wagging Tail", RegionShape.Oval(0.73f, 0.65f, 0.10f, 0.045f, -40f), "tail"),
            VectorRegion("pup_ear_l", "Left Floppy Ear", RegionShape.Oval(0.28f, 0.40f, 0.085f, 0.14f, 18f), "body"),
            VectorRegion("pup_ear_r", "Right Floppy Ear", RegionShape.Oval(0.72f, 0.40f, 0.085f, 0.14f, -18f), "body"),
            VectorRegion("pup_body", "Puppy Body", RegionShape.Oval(0.50f, 0.67f, 0.19f, 0.17f), "body"),
            VectorRegion("pup_belly", "Belly", RegionShape.Oval(0.50f, 0.70f, 0.10f, 0.11f), "body"),
            VectorRegion("pup_collar", "Puppy Collar", RegionShape.RoundedRect(0.38f, 0.49f, 0.62f, 0.54f, 0.02f), "body"),
            VectorRegion("pup_tag", "Heart Tag", RegionShape.Heart(0.50f, 0.57f, 0.038f), "star"),
            VectorRegion("pup_head", "Puppy Head", RegionShape.Oval(0.50f, 0.36f, 0.18f, 0.15f), "body"),
            VectorRegion("pup_spot", "Eye Patch", RegionShape.Oval(0.42f, 0.34f, 0.065f, 0.055f), "body"),
            VectorRegion("pup_snout", "Snout", RegionShape.Oval(0.50f, 0.42f, 0.085f, 0.058f), "body"),
            VectorRegion("pup_eye_l", "Left Eye", RegionShape.Oval(0.43f, 0.34f, 0.018f, 0.022f), "eye", 0xFF39344B, true),
            VectorRegion("pup_eye_r", "Right Eye", RegionShape.Oval(0.57f, 0.34f, 0.018f, 0.022f), "eye", 0xFF39344B, true),
            VectorRegion("pup_nose", "Puppy Nose", RegionShape.Oval(0.50f, 0.40f, 0.032f, 0.022f), "body"),
            VectorRegion("pup_paw_l", "Left Paw", RegionShape.Oval(0.40f, 0.83f, 0.065f, 0.045f), "body"),
            VectorRegion("pup_paw_r", "Right Paw", RegionShape.Oval(0.60f, 0.83f, 0.065f, 0.045f), "body")
        )
    )

    private fun buildCastle(): VectorIllustration = VectorIllustration(
        templateId = "castle",
        regions = listOf(
            VectorRegion("cs_cloud_l", "Cloud 1", RegionShape.Cloud(0.18f, 0.18f, 0.20f, 0.10f), "cloud"),
            VectorRegion("cs_cloud_r", "Cloud 2", RegionShape.Cloud(0.82f, 0.20f, 0.18f, 0.09f), "cloud"),
            VectorRegion("cs_hill", "Green Hill", RegionShape.Oval(0.50f, 0.88f, 0.44f, 0.10f), "body"),
            // Towers
            VectorRegion("cs_tower_l", "Left Tower", RegionShape.RoundedRect(0.18f, 0.40f, 0.33f, 0.82f, 0.015f), "body"),
            VectorRegion("cs_tower_r", "Right Tower", RegionShape.RoundedRect(0.67f, 0.40f, 0.82f, 0.82f, 0.015f), "body"),
            VectorRegion("cs_tower_m", "Center Tower", RegionShape.RoundedRect(0.40f, 0.28f, 0.60f, 0.56f, 0.015f), "body"),
            // Main Wall
            VectorRegion("cs_wall", "Castle Wall", RegionShape.RoundedRect(0.30f, 0.52f, 0.70f, 0.82f, 0.015f), "body"),
            // Roofs
            VectorRegion("cs_roof_l", "Left Roof", RegionShape.Polygon(listOf(0.15f to 0.41f, 0.255f to 0.23f, 0.36f to 0.41f)), "body"),
            VectorRegion("cs_roof_r", "Right Roof", RegionShape.Polygon(listOf(0.64f to 0.41f, 0.745f to 0.23f, 0.85f to 0.41f)), "body"),
            VectorRegion("cs_roof_m", "Center Roof", RegionShape.Polygon(listOf(0.37f to 0.29f, 0.50f to 0.11f, 0.63f to 0.29f)), "body"),
            // Flags
            VectorRegion("cs_flag_m", "Royal Flag", RegionShape.Polygon(listOf(0.50f to 0.11f, 0.61f to 0.145f, 0.50f to 0.18f)), "mane"),
            // Door & Windows
            VectorRegion("cs_door", "Castle Gate", RegionShape.RoundedRect(0.43f, 0.63f, 0.57f, 0.82f, 0.07f), "body"),
            VectorRegion("cs_win_l", "Left Window", RegionShape.RoundedRect(0.225f, 0.49f, 0.285f, 0.58f, 0.03f), "star"),
            VectorRegion("cs_win_r", "Right Window", RegionShape.RoundedRect(0.715f, 0.49f, 0.775f, 0.58f, 0.03f), "star"),
            VectorRegion("cs_win_m", "Center Window", RegionShape.Oval(0.50f, 0.40f, 0.045f, 0.055f), "star")
        )
    )

    private fun buildCupcake(): VectorIllustration = VectorIllustration(
        templateId = "cupcake",
        regions = listOf(
            VectorRegion("cc_wrapper", "Cupcake Liner", RegionShape.Polygon(listOf(0.28f to 0.54f, 0.72f to 0.54f, 0.64f to 0.85f, 0.36f to 0.85f)), "body"),
            VectorRegion("cc_stripe_1", "Wrapper Stripe 1", RegionShape.RoundedRect(0.41f, 0.55f, 0.46f, 0.84f, 0.01f), "body"),
            VectorRegion("cc_stripe_2", "Wrapper Stripe 2", RegionShape.RoundedRect(0.54f, 0.55f, 0.59f, 0.84f, 0.01f), "body"),
            VectorRegion("cc_frost_1", "Bottom Frosting", RegionShape.Oval(0.50f, 0.50f, 0.26f, 0.10f), "body"),
            VectorRegion("cc_frost_2", "Middle Frosting", RegionShape.Oval(0.50f, 0.39f, 0.20f, 0.09f), "body"),
            VectorRegion("cc_frost_3", "Top Swirl", RegionShape.Oval(0.50f, 0.29f, 0.12f, 0.075f), "body"),
            VectorRegion("cc_cherry", "Cherry on Top", RegionShape.Oval(0.50f, 0.19f, 0.058f, 0.058f), "star"),
            VectorRegion("cc_spr_1", "Star Sprinkle 1", RegionShape.Star(0.36f, 0.48f, 0.032f, 0.015f), "star"),
            VectorRegion("cc_spr_2", "Star Sprinkle 2", RegionShape.Star(0.62f, 0.47f, 0.032f, 0.015f), "star"),
            VectorRegion("cc_spr_3", "Heart Sprinkle", RegionShape.Heart(0.50f, 0.38f, 0.034f), "star")
        )
    )

    private fun buildCar(): VectorIllustration = VectorIllustration(
        templateId = "car",
        regions = listOf(
            VectorRegion("car_cloud", "Sky Cloud", RegionShape.Cloud(0.24f, 0.20f, 0.24f, 0.11f), "cloud"),
            VectorRegion("car_sun", "Sun", RegionShape.Oval(0.82f, 0.18f, 0.07f, 0.07f), "ray"),
            VectorRegion("car_roof", "Car Cabin", RegionShape.Oval(0.49f, 0.48f, 0.22f, 0.14f), "body"),
            VectorRegion("car_body", "Car Body", RegionShape.RoundedRect(0.14f, 0.50f, 0.86f, 0.72f, 0.08f), "body"),
            VectorRegion("car_win_l", "Back Window", RegionShape.RoundedRect(0.32f, 0.40f, 0.48f, 0.52f, 0.03f), "body"),
            VectorRegion("car_win_r", "Front Window", RegionShape.RoundedRect(0.51f, 0.40f, 0.67f, 0.52f, 0.03f), "body"),
            VectorRegion("car_stripe", "Racing Stripe", RegionShape.RoundedRect(0.16f, 0.59f, 0.84f, 0.64f, 0.015f), "body"),
            VectorRegion("car_light", "Headlight", RegionShape.Oval(0.83f, 0.56f, 0.035f, 0.042f), "star"),
            VectorRegion("car_wheel_l", "Back Tire", RegionShape.Oval(0.30f, 0.72f, 0.095f, 0.095f), "body"),
            VectorRegion("car_hub_l", "Back Hubcap", RegionShape.Oval(0.30f, 0.72f, 0.048f, 0.048f), "body"),
            VectorRegion("car_wheel_r", "Front Tire", RegionShape.Oval(0.70f, 0.72f, 0.095f, 0.095f), "body"),
            VectorRegion("car_hub_r", "Front Hubcap", RegionShape.Oval(0.70f, 0.72f, 0.048f, 0.048f), "body")
        )
    )

    private fun buildTrain(): VectorIllustration = VectorIllustration(
        templateId = "train",
        regions = listOf(
            VectorRegion("tr_smoke_1", "Smoke Puff 1", RegionShape.Cloud(0.70f, 0.21f, 0.16f, 0.09f), "cloud"),
            VectorRegion("tr_smoke_2", "Smoke Puff 2", RegionShape.Cloud(0.54f, 0.16f, 0.18f, 0.09f), "cloud"),
            VectorRegion("tr_stack", "Smokestack", RegionShape.RoundedRect(0.65f, 0.30f, 0.74f, 0.48f, 0.02f), "body"),
            VectorRegion("tr_cab", "Engine Cab", RegionShape.RoundedRect(0.18f, 0.34f, 0.44f, 0.68f, 0.03f), "body"),
            VectorRegion("tr_cab_roof", "Cab Roof", RegionShape.RoundedRect(0.14f, 0.29f, 0.47f, 0.36f, 0.02f), "body"),
            VectorRegion("tr_cab_win", "Cab Window", RegionShape.RoundedRect(0.24f, 0.40f, 0.38f, 0.54f, 0.02f), "body"),
            VectorRegion("tr_boiler", "Boiler", RegionShape.RoundedRect(0.42f, 0.45f, 0.80f, 0.68f, 0.04f), "body"),
            VectorRegion("tr_bumper", "Cowcatcher", RegionShape.Polygon(listOf(0.78f to 0.60f, 0.90f to 0.72f, 0.78f to 0.72f)), "body"),
            VectorRegion("tr_w1", "Big Wheel", RegionShape.Oval(0.28f, 0.72f, 0.095f, 0.095f), "body"),
            VectorRegion("tr_w2", "Middle Wheel", RegionShape.Oval(0.52f, 0.74f, 0.075f, 0.075f), "body"),
            VectorRegion("tr_w3", "Front Wheel", RegionShape.Oval(0.70f, 0.74f, 0.075f, 0.075f), "body")
        )
    )

    private fun buildSailboat(): VectorIllustration = VectorIllustration(
        templateId = "sailboat",
        regions = listOf(
            VectorRegion("sb_sun", "Bright Sun", RegionShape.Oval(0.80f, 0.19f, 0.08f, 0.08f), "ray"),
            VectorRegion("sb_cloud", "Fluffy Cloud", RegionShape.Cloud(0.22f, 0.21f, 0.22f, 0.10f), "cloud"),
            VectorRegion("sb_flag", "Boat Flag", RegionShape.Polygon(listOf(0.50f to 0.16f, 0.62f to 0.20f, 0.50f to 0.24f)), "mane"),
            VectorRegion("sb_sail_l", "Left Sail", RegionShape.Polygon(listOf(0.48f to 0.24f, 0.22f to 0.60f, 0.48f to 0.60f)), "body"),
            VectorRegion("sb_sail_r", "Right Sail", RegionShape.Polygon(listOf(0.52f to 0.26f, 0.78f to 0.60f, 0.52f to 0.60f)), "body"),
            VectorRegion("sb_hull", "Boat Hull", RegionShape.Polygon(listOf(0.16f to 0.63f, 0.84f to 0.63f, 0.74f to 0.79f, 0.26f to 0.79f)), "body"),
            VectorRegion("sb_port_1", "Porthole 1", RegionShape.Oval(0.38f, 0.71f, 0.036f, 0.036f), "body"),
            VectorRegion("sb_port_2", "Porthole 2", RegionShape.Oval(0.50f, 0.71f, 0.036f, 0.036f), "body"),
            VectorRegion("sb_port_3", "Porthole 3", RegionShape.Oval(0.62f, 0.71f, 0.036f, 0.036f), "body"),
            VectorRegion("sb_wave", "Ocean Wave", RegionShape.RoundedRect(0.08f, 0.78f, 0.92f, 0.89f, 0.05f), "body")
        )
    )

    private fun buildOctopus(): VectorIllustration = VectorIllustration(
        templateId = "octopus",
        regions = listOf(
            VectorRegion("oc_bub_1", "Bubble 1", RegionShape.Oval(0.18f, 0.22f, 0.045f, 0.045f), "bubble"),
            VectorRegion("oc_bub_2", "Bubble 2", RegionShape.Oval(0.84f, 0.26f, 0.038f, 0.038f), "bubble"),
            VectorRegion("oc_t1", "Tentacle 1", RegionShape.Oval(0.22f, 0.64f, 0.13f, 0.05f, -35f), "fin"),
            VectorRegion("oc_t2", "Tentacle 2", RegionShape.Oval(0.32f, 0.74f, 0.12f, 0.05f, -65f), "fin"),
            VectorRegion("oc_t3", "Tentacle 3", RegionShape.Oval(0.45f, 0.78f, 0.05f, 0.11f, -10f), "fin"),
            VectorRegion("oc_t4", "Tentacle 4", RegionShape.Oval(0.55f, 0.78f, 0.05f, 0.11f, 10f), "fin"),
            VectorRegion("oc_t5", "Tentacle 5", RegionShape.Oval(0.68f, 0.74f, 0.12f, 0.05f, 65f), "fin"),
            VectorRegion("oc_t6", "Tentacle 6", RegionShape.Oval(0.78f, 0.64f, 0.13f, 0.05f, 35f), "fin"),
            VectorRegion("oc_head", "Octopus Head", RegionShape.Oval(0.50f, 0.44f, 0.22f, 0.20f), "body"),
            VectorRegion("oc_spot_1", "Head Spot 1", RegionShape.Oval(0.39f, 0.34f, 0.04f, 0.032f), "body"),
            VectorRegion("oc_spot_2", "Head Spot 2", RegionShape.Oval(0.60f, 0.33f, 0.036f, 0.028f), "body"),
            VectorRegion("oc_eye_l", "Left Eye", RegionShape.Oval(0.42f, 0.46f, 0.022f, 0.026f), "eye", 0xFF39344B, true),
            VectorRegion("oc_eye_r", "Right Eye", RegionShape.Oval(0.58f, 0.46f, 0.022f, 0.026f), "eye", 0xFF39344B, true)
        ),
        decorativeStrokes = listOf(
            listOf(0.45f to 0.54f, 0.50f to 0.57f, 0.55f to 0.54f)
        )
    )

    private fun buildWhale(): VectorIllustration = VectorIllustration(
        templateId = "whale",
        regions = listOf(
            VectorRegion("wh_drop_1", "Water Spout Left", RegionShape.Oval(0.44f, 0.21f, 0.055f, 0.038f, -35f), "bubble"),
            VectorRegion("wh_drop_2", "Water Spout Right", RegionShape.Oval(0.58f, 0.21f, 0.055f, 0.038f, 35f), "bubble"),
            VectorRegion("wh_tail_1", "Tail Fluke Top", RegionShape.Oval(0.81f, 0.45f, 0.095f, 0.048f, -35f), "tail"),
            VectorRegion("wh_tail_2", "Tail Fluke Bottom", RegionShape.Oval(0.81f, 0.58f, 0.095f, 0.048f, 35f), "tail"),
            VectorRegion("wh_body", "Whale Body", RegionShape.Oval(0.46f, 0.55f, 0.30f, 0.20f), "body"),
            VectorRegion("wh_belly", "Whale Belly", RegionShape.Oval(0.41f, 0.65f, 0.20f, 0.095f), "body"),
            VectorRegion("wh_fin", "Side Fin", RegionShape.Oval(0.53f, 0.68f, 0.095f, 0.05f, 28f), "fin"),
            VectorRegion("wh_eye", "Whale Eye", RegionShape.Oval(0.30f, 0.51f, 0.022f, 0.026f), "eye", 0xFF39344B, true),
            VectorRegion("wh_cheek", "Cheek", RegionShape.Oval(0.34f, 0.57f, 0.030f, 0.020f), "body")
        ),
        decorativeStrokes = listOf(
            listOf(0.51f to 0.35f, 0.51f to 0.24f),
            listOf(0.20f to 0.60f, 0.28f to 0.63f, 0.35f to 0.60f)
        )
    )

    private fun buildLadybug(): VectorIllustration = VectorIllustration(
        templateId = "ladybug",
        regions = listOf(
            VectorRegion("lb_leaf", "Garden Leaf", RegionShape.Oval(0.50f, 0.78f, 0.38f, 0.11f), "leaf"),
            VectorRegion("lb_head", "Ladybug Head", RegionShape.Oval(0.50f, 0.29f, 0.13f, 0.10f), "body"),
            VectorRegion("lb_wing_l", "Left Wing Shell", RegionShape.Oval(0.39f, 0.55f, 0.15f, 0.22f, 10f), "left_wing"),
            VectorRegion("lb_wing_r", "Right Wing Shell", RegionShape.Oval(0.61f, 0.55f, 0.15f, 0.22f, -10f), "right_wing"),
            VectorRegion("lb_s1", "Spot 1", RegionShape.Oval(0.36f, 0.47f, 0.045f, 0.045f), "left_wing"),
            VectorRegion("lb_s2", "Spot 2", RegionShape.Oval(0.39f, 0.63f, 0.042f, 0.042f), "left_wing"),
            VectorRegion("lb_s3", "Spot 3", RegionShape.Oval(0.64f, 0.47f, 0.045f, 0.045f), "right_wing"),
            VectorRegion("lb_s4", "Spot 4", RegionShape.Oval(0.61f, 0.63f, 0.042f, 0.042f), "right_wing"),
            VectorRegion("lb_eye_l", "Left Eye", RegionShape.Oval(0.45f, 0.28f, 0.018f, 0.022f), "eye", 0xFF39344B, true),
            VectorRegion("lb_eye_r", "Right Eye", RegionShape.Oval(0.55f, 0.28f, 0.018f, 0.022f), "eye", 0xFF39344B, true)
        ),
        decorativeStrokes = listOf(
            listOf(0.44f to 0.21f, 0.38f to 0.14f),
            listOf(0.56f to 0.21f, 0.62f to 0.14f)
        )
    )

    private fun buildBee(): VectorIllustration = VectorIllustration(
        templateId = "bee",
        regions = listOf(
            VectorRegion("bee_wl", "Left Wing", RegionShape.Oval(0.40f, 0.33f, 0.12f, 0.14f, -20f), "left_wing"),
            VectorRegion("bee_wr", "Right Wing", RegionShape.Oval(0.56f, 0.33f, 0.12f, 0.14f, 20f), "right_wing"),
            VectorRegion("bee_body", "Bee Body", RegionShape.Oval(0.50f, 0.57f, 0.24f, 0.16f), "body"),
            VectorRegion("bee_st1", "Stripe 1", RegionShape.RoundedRect(0.39f, 0.43f, 0.45f, 0.71f, 0.02f), "body"),
            VectorRegion("bee_st2", "Stripe 2", RegionShape.RoundedRect(0.51f, 0.42f, 0.57f, 0.72f, 0.02f), "body"),
            VectorRegion("bee_head", "Bee Face", RegionShape.Oval(0.71f, 0.56f, 0.11f, 0.11f), "body"),
            VectorRegion("bee_eye", "Bee Eye", RegionShape.Oval(0.74f, 0.53f, 0.020f, 0.024f), "eye", 0xFF39344B, true),
            VectorRegion("bee_cheek", "Cheek", RegionShape.Oval(0.75f, 0.59f, 0.024f, 0.018f), "body")
        ),
        decorativeStrokes = listOf(
            listOf(0.72f to 0.46f, 0.77f to 0.37f),
            listOf(0.76f to 0.47f, 0.84f to 0.40f)
        )
    )

    private fun buildIceCream(): VectorIllustration = VectorIllustration(
        templateId = "icecream",
        regions = listOf(
            VectorRegion("ic_cone", "Waffle Cone", RegionShape.Polygon(listOf(0.32f to 0.54f, 0.68f to 0.54f, 0.50f to 0.89f)), "body"),
            VectorRegion("ic_sc1", "Left Scoop", RegionShape.Oval(0.39f, 0.47f, 0.12f, 0.11f), "body"),
            VectorRegion("ic_sc2", "Right Scoop", RegionShape.Oval(0.61f, 0.47f, 0.12f, 0.11f), "body"),
            VectorRegion("ic_sc3", "Top Scoop", RegionShape.Oval(0.50f, 0.34f, 0.13f, 0.12f), "body"),
            VectorRegion("ic_cherry", "Cherry", RegionShape.Oval(0.50f, 0.19f, 0.055f, 0.055f), "star"),
            VectorRegion("ic_star1", "Star 1", RegionShape.Star(0.22f, 0.28f, 0.05f, 0.024f), "star"),
            VectorRegion("ic_star2", "Star 2", RegionShape.Star(0.78f, 0.30f, 0.05f, 0.024f), "star")
        )
    )

    private fun buildHouse(): VectorIllustration = VectorIllustration(
        templateId = "house",
        regions = listOf(
            VectorRegion("hs_sun", "Sun", RegionShape.Oval(0.83f, 0.17f, 0.075f, 0.075f), "ray"),
            VectorRegion("hs_cloud", "Cloud", RegionShape.Cloud(0.20f, 0.18f, 0.22f, 0.10f), "cloud"),
            VectorRegion("hs_grass", "Garden", RegionShape.Oval(0.50f, 0.88f, 0.45f, 0.09f), "body"),
            VectorRegion("hs_chimney", "Chimney", RegionShape.RoundedRect(0.62f, 0.24f, 0.72f, 0.44f, 0.015f), "body"),
            VectorRegion("hs_wall", "House Wall", RegionShape.RoundedRect(0.24f, 0.46f, 0.76f, 0.84f, 0.02f), "body"),
            VectorRegion("hs_roof", "House Roof", RegionShape.Polygon(listOf(0.16f to 0.48f, 0.50f to 0.20f, 0.84f to 0.48f)), "body"),
            VectorRegion("hs_door", "Front Door", RegionShape.RoundedRect(0.43f, 0.60f, 0.57f, 0.84f, 0.04f), "body"),
            VectorRegion("hs_win_l", "Left Window", RegionShape.RoundedRect(0.29f, 0.55f, 0.39f, 0.67f, 0.02f), "body"),
            VectorRegion("hs_win_r", "Right Window", RegionShape.RoundedRect(0.61f, 0.55f, 0.71f, 0.67f, 0.02f), "body"),
            VectorRegion("hs_heart", "Attic Heart", RegionShape.Heart(0.50f, 0.37f, 0.048f), "star")
        )
    )

    private fun buildMonster(): VectorIllustration = VectorIllustration(
        templateId = "monster",
        regions = listOf(
            VectorRegion("mn_horn_l", "Left Horn", RegionShape.Polygon(listOf(0.34f to 0.27f, 0.28f to 0.14f, 0.43f to 0.23f)), "horn"),
            VectorRegion("mn_horn_r", "Right Horn", RegionShape.Polygon(listOf(0.66f to 0.27f, 0.72f to 0.14f, 0.57f to 0.23f)), "horn"),
            VectorRegion("mn_arm_l", "Left Arm", RegionShape.Oval(0.22f, 0.54f, 0.09f, 0.055f, -25f), "body"),
            VectorRegion("mn_arm_r", "Right Arm", RegionShape.Oval(0.78f, 0.54f, 0.09f, 0.055f, 25f), "body"),
            VectorRegion("mn_foot_l", "Left Foot", RegionShape.Oval(0.39f, 0.83f, 0.085f, 0.05f), "body"),
            VectorRegion("mn_foot_r", "Right Foot", RegionShape.Oval(0.61f, 0.83f, 0.085f, 0.05f), "body"),
            VectorRegion("mn_body", "Monster Body", RegionShape.Oval(0.50f, 0.54f, 0.24f, 0.28f), "body"),
            VectorRegion("mn_belly", "Monster Belly", RegionShape.Oval(0.50f, 0.65f, 0.14f, 0.11f), "body"),
            VectorRegion("mn_eye_w", "Big Eye", RegionShape.Oval(0.50f, 0.39f, 0.085f, 0.085f), "body"),
            VectorRegion("mn_eye_p", "Eye Pupil", RegionShape.Oval(0.50f, 0.39f, 0.040f, 0.040f), "eye", 0xFF39344B, true),
            VectorRegion("mn_spot1", "Spot 1", RegionShape.Oval(0.35f, 0.54f, 0.042f, 0.036f), "body"),
            VectorRegion("mn_spot2", "Spot 2", RegionShape.Oval(0.65f, 0.52f, 0.038f, 0.034f), "body")
        ),
        decorativeStrokes = listOf(
            listOf(0.40f to 0.51f, 0.50f to 0.56f, 0.60f to 0.51f)
        )
    )

    private fun buildPlanetUfo(): VectorIllustration = VectorIllustration(
        templateId = "planet_ufo",
        regions = listOf(
            VectorRegion("sp_star_1", "Star 1", RegionShape.Star(0.16f, 0.20f, 0.055f, 0.026f), "star"),
            VectorRegion("sp_star_2", "Star 2", RegionShape.Star(0.84f, 0.22f, 0.055f, 0.026f), "star"),
            VectorRegion("sp_beam", "Magic Beam", RegionShape.Polygon(listOf(0.36f to 0.55f, 0.64f to 0.55f, 0.76f to 0.87f, 0.24f to 0.87f)), "flame"),
            VectorRegion("sp_dome", "Glass Dome", RegionShape.Oval(0.50f, 0.37f, 0.17f, 0.14f), "body"),
            VectorRegion("sp_saucer", "Spaceship Body", RegionShape.Oval(0.50f, 0.49f, 0.34f, 0.11f), "body"),
            VectorRegion("sp_l1", "Light 1", RegionShape.Oval(0.30f, 0.49f, 0.042f, 0.036f), "star"),
            VectorRegion("sp_l2", "Light 2", RegionShape.Oval(0.50f, 0.51f, 0.045f, 0.038f), "star"),
            VectorRegion("sp_l3", "Light 3", RegionShape.Oval(0.70f, 0.49f, 0.042f, 0.036f), "star"),
            VectorRegion("sp_alien", "Friendly Alien", RegionShape.Oval(0.50f, 0.38f, 0.075f, 0.068f), "body"),
            VectorRegion("sp_eye_l", "Alien Eye L", RegionShape.Oval(0.47f, 0.37f, 0.015f, 0.018f), "eye", 0xFF39344B, true),
            VectorRegion("sp_eye_r", "Alien Eye R", RegionShape.Oval(0.53f, 0.37f, 0.015f, 0.018f), "eye", 0xFF39344B, true)
        )
    )

    private fun buildFestiveTree(): VectorIllustration = VectorIllustration(
        templateId = "festive_tree",
        regions = listOf(
            VectorRegion("ft_trunk", "Tree Trunk", RegionShape.RoundedRect(0.44f, 0.74f, 0.56f, 0.87f, 0.02f), "body"),
            VectorRegion("ft_t3", "Bottom Tree Tier", RegionShape.Polygon(listOf(0.18f to 0.76f, 0.50f to 0.48f, 0.82f to 0.76f)), "leaf"),
            VectorRegion("ft_t2", "Middle Tree Tier", RegionShape.Polygon(listOf(0.24f to 0.59f, 0.50f to 0.34f, 0.76f to 0.59f)), "leaf"),
            VectorRegion("ft_t1", "Top Tree Tier", RegionShape.Polygon(listOf(0.32f to 0.43f, 0.50f to 0.21f, 0.68f to 0.43f)), "leaf"),
            VectorRegion("ft_star", "Top Star", RegionShape.Star(0.50f, 0.17f, 0.078f, 0.036f), "star"),
            VectorRegion("ft_o1", "Ornament 1", RegionShape.Oval(0.42f, 0.40f, 0.036f, 0.036f), "star"),
            VectorRegion("ft_o2", "Ornament 2", RegionShape.Oval(0.57f, 0.51f, 0.038f, 0.038f), "star"),
            VectorRegion("ft_o3", "Ornament 3", RegionShape.Oval(0.38f, 0.64f, 0.040f, 0.040f), "star"),
            VectorRegion("ft_o4", "Ornament 4", RegionShape.Oval(0.61f, 0.68f, 0.040f, 0.040f), "star")
        )
    )
}
