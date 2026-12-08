package com.example.client.model;

import com.example.GAG;
import com.example.client.render.GodzillaRenderState;
import com.example.entity.Ability;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * Godzilla-Modell (2019-Stil). Die Quader stammen aus dem Modell-Generator (55 Teile:
 * Körper, Kopf mit Zähnen, Arme mit Krallen, Beine, 7-teiliger Schwanz und drei Reihen Rückenplatten).
 */
public class GodzillaModel extends EntityModel<GodzillaRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(GAG.id("godzilla"), "main");
	public static final ModelLayerLocation LAYER_MINUS_ONE = new ModelLayerLocation(GAG.id("godzilla_minus_one"), "main");

	private final ModelPart pelvis, torso, neck, head, jaw;
	private final ModelPart armL, armR, forearmL, forearmR, handL, handR;
	private final ModelPart thighL, thighR, shinL, shinR, footL, footR;
	private final ModelPart[] tail = new ModelPart[7];
	/** Alle Rückenplatten von Kopf bis Schwanz (für die Plattenwelle beim Nuklear-Strahl). */
	private final List<ModelPart> plates = new ArrayList<>();
	/** Zusatzteile der wiedergeborenen Form (Minus One 2026): nur dann sichtbar. */
	private final List<ModelPart> reborn = new ArrayList<>();

	private record Base(ModelPart p, float x, float y, float z, float rx, float ry, float rz) {
		void reset() {
			p.x = x; p.y = y; p.z = z;
			p.xRot = rx; p.yRot = ry; p.zRot = rz;
		}
	}

	private final List<Base> bases = new ArrayList<>();

	private ModelPart reg(ModelPart p) {
		bases.add(new Base(p, p.x, p.y, p.z, p.xRot, p.yRot, p.zRot));
		return p;
	}

	public GodzillaModel(ModelPart root) {
		super(root);
		this.pelvis = reg(root.getChild("pelvis"));
		this.torso = reg(pelvis.getChild("torso"));
		this.neck = reg(torso.getChild("neck"));
		this.head = reg(neck.getChild("head"));
		this.jaw = reg(head.getChild("jaw"));
		this.armL = reg(torso.getChild("armL"));
		this.armR = reg(torso.getChild("armR"));
		this.forearmL = reg(armL.getChild("forearmL"));
		this.forearmR = reg(armR.getChild("forearmR"));
		this.handL = reg(forearmL.getChild("handL"));
		this.handR = reg(forearmR.getChild("handR"));
		this.thighL = reg(pelvis.getChild("thighL"));
		this.thighR = reg(pelvis.getChild("thighR"));
		this.shinL = reg(thighL.getChild("shinL"));
		this.shinR = reg(thighR.getChild("shinR"));
		this.footL = reg(shinL.getChild("footL"));
		this.footR = reg(shinR.getChild("footR"));
		ModelPart prev = pelvis;
		for (int i = 0; i < 7; i++) {
			tail[i] = reg(prev.getChild("tail" + i));
			prev = tail[i];
		}
		addPlate(neck, "plateN0");
		for (int i = 0; i < 4; i++) {
			addPlate(torso, "plateT" + i);
			addPlate(torso, "plateTL" + i);
			addPlate(torso, "plateTR" + i);
		}
		addPlate(pelvis, "plateP0");
		addPlate(pelvis, "plateP1L");
		addPlate(pelvis, "plateP1R");
		for (int i = 0; i < 7; i++) {
			addPlate(tail[i], "plateK" + i);
			addPlate(tail[i], "plateKL" + i);
			addPlate(tail[i], "plateKR" + i);
		}
		addExtra(head, "xHeadSpike");
		addExtra(torso, "xShoulder");
		addExtra(torso, "xBelly");
		addExtra(neck, "xThroat");
		addExtra(thighL, "xThighL");
		addExtra(thighR, "xThighR");
		addExtra(footL, "xClawFootL");
		addExtra(footR, "xClawFootR");
		addExtra(handL, "xClawHandL");
		addExtra(handR, "xClawHandR");
	}

	private void addPlate(ModelPart parent, String name) {
		if (parent.hasChild(name)) {
			ModelPart plate = reg(parent.getChild(name));
			this.plates.add(plate);
			if (plate.hasChild("xp_" + name)) {
				this.reborn.add(plate.getChild("xp_" + name));
			}
		}
	}

	private void addExtra(ModelPart parent, String name) {
		if (parent.hasChild(name)) {
			ModelPart p = parent.getChild(name);
			p.visible = false;
			this.reborn.add(p);
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition pelvis = root.addOrReplaceChild("pelvis", CubeListBuilder.create()
					.texOffs(37, 53).addBox(-14F, -10F, -10F, 28F, 20F, 22F)
					.texOffs(74, 106).addBox(-12F, -6F, 8F, 24F, 14F, 8F)
					.texOffs(111, 11).addBox(-16F, -4F, -6F, 5F, 14F, 14F)
					.texOffs(10, 64).addBox(11F, -4F, -6F, 5F, 14F, 14F),
					PartPose.offset(0F, -26.853F, 0F));
		
				PartDefinition torso = pelvis.addOrReplaceChild("torso", CubeListBuilder.create()
					.texOffs(41, 127).addBox(-15F, -14F, -11F, 30F, 16F, 22F)
					.texOffs(6, 56).addBox(-18F, -32F, -12F, 36F, 20F, 25F)
					.texOffs(67, 63).addBox(-12F, -37F, -6F, 24F, 6F, 16F)
					.texOffs(185, 216).addBox(-9F, -13F, -12.2F, 18F, 14F, 1.2F)
					.texOffs(176, 233).addBox(-10F, -31F, -13.2F, 20F, 18F, 1.2F)
					.texOffs(94, 62).addBox(-21F, -31F, -7F, 7F, 8F, 12F)
					.texOffs(131, 115).addBox(14F, -31F, -7F, 7F, 8F, 12F),
					PartPose.offsetAndRotation(0F, -9F, -1F, 0.3F, 0F, 0F));
		
				PartDefinition neck = torso.addOrReplaceChild("neck", CubeListBuilder.create()
					.texOffs(108, 52).addBox(-8F, -12F, -8F, 16F, 14F, 16F)
					.texOffs(201, 205).addBox(-5F, -11F, -9F, 10F, 12F, 1.2F),
					PartPose.offsetAndRotation(0F, -33F, -5F, -0.4F, 0F, 0F));
		
				PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
					.texOffs(70, 7).addBox(-8F, -12F, -12F, 16F, 13F, 16F)
					.texOffs(83, 40).addBox(-7F, -9F, -26F, 14F, 10F, 15F)
					.texOffs(24, 28).addBox(-4F, -11F, -25F, 8F, 3F, 9F)
					.texOffs(45, 86).addBox(-10F, -13F, -14F, 6F, 4F, 9F)
					.texOffs(82, 139).addBox(4F, -13F, -14F, 6F, 4F, 9F)
					.texOffs(87, 41).addBox(-10F, -5F, -10F, 3F, 7F, 8F)
					.texOffs(124, 94).addBox(7F, -5F, -10F, 3F, 7F, 8F)
					.texOffs(57, 209).addBox(-3.5F, -8F, -26.6F, 2F, 1.5F, 1F)
					.texOffs(4, 217).addBox(1.5F, -8F, -26.6F, 2F, 1.5F, 1F)
					.texOffs(79, 249).addBox(-8.6F, -8F, -15F, 1.2F, 2.5F, 3.5F)
					.texOffs(72, 242).addBox(7.4F, -8F, -15F, 1.2F, 2.5F, 3.5F)
					.texOffs(55, 199).addBox(-8.6F, -4F, -2F, 1.2F, 3F, 3F)
					.texOffs(5, 210).addBox(7.4F, -4F, -2F, 1.2F, 3F, 3F)
					.texOffs(15, 191).addBox(-6.5F, 1F, -25F, 13F, 0.8F, 23F)
					.texOffs(33, 224).addBox(-7F, 1F, -25F, 1.2F, 2.8F, 1.2F)
					.texOffs(11, 249).addBox(5.8F, 1F, -25F, 1.2F, 2.8F, 1.2F)
					.texOffs(48, 246).addBox(-7F, 1F, -22.9F, 1.2F, 2.8F, 1.2F)
					.texOffs(26, 243).addBox(5.8F, 1F, -22.9F, 1.2F, 2.8F, 1.2F)
					.texOffs(4, 240).addBox(-7F, 1F, -20.8F, 1.2F, 2.8F, 1.2F)
					.texOffs(41, 237).addBox(5.8F, 1F, -20.8F, 1.2F, 2.8F, 1.2F)
					.texOffs(19, 234).addBox(-7F, 1F, -18.7F, 1.2F, 2.8F, 1.2F)
					.texOffs(56, 231).addBox(5.8F, 1F, -18.7F, 1.2F, 2.8F, 1.2F)
					.texOffs(34, 228).addBox(-7F, 1F, -16.6F, 1.2F, 2.8F, 1.2F)
					.texOffs(12, 225).addBox(5.8F, 1F, -16.6F, 1.2F, 2.8F, 1.2F)
					.texOffs(49, 250).addBox(-7F, 1F, -14.5F, 1.2F, 2.8F, 1.2F)
					.texOffs(27, 247).addBox(5.8F, 1F, -14.5F, 1.2F, 2.8F, 1.2F)
					.texOffs(5, 244).addBox(-7F, 1F, -12.4F, 1.2F, 2.8F, 1.2F)
					.texOffs(42, 241).addBox(5.8F, 1F, -12.4F, 1.2F, 2.8F, 1.2F)
					.texOffs(20, 236).addBox(-5.4F, 1F, -26.2F, 1.2F, 3F, 1.2F)
					.texOffs(57, 235).addBox(-3.5F, 1F, -26.2F, 1.2F, 3F, 1.2F)
					.texOffs(35, 234).addBox(-1.6F, 1F, -26.2F, 1.2F, 3F, 1.2F)
					.texOffs(13, 233).addBox(0.3F, 1F, -26.2F, 1.2F, 3F, 1.2F)
					.texOffs(50, 232).addBox(2.2F, 1F, -26.2F, 1.2F, 3F, 1.2F)
					.texOffs(28, 231).addBox(4.1F, 1F, -26.2F, 1.2F, 3F, 1.2F),
					PartPose.offsetAndRotation(0F, -11F, -2F, 0.2F, 0F, 0F));
		
				PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
					.texOffs(80, 144).addBox(-6.5F, 0F, -23F, 13F, 4F, 22F)
					.texOffs(13, 47).addBox(-5F, 1F, -25F, 10F, 3F, 3F)
					.texOffs(0, 194).addBox(-5.2F, -0.8F, -21F, 10.4F, 0.9F, 19F)
					.texOffs(58, 239).addBox(-6.2F, -2.4F, -23F, 1.1F, 2.4F, 1.1F)
					.texOffs(36, 236).addBox(5.1F, -2.4F, -23F, 1.1F, 2.4F, 1.1F)
					.texOffs(14, 233).addBox(-6.2F, -2.4F, -20.6F, 1.1F, 2.4F, 1.1F)
					.texOffs(51, 230).addBox(5.1F, -2.4F, -20.6F, 1.1F, 2.4F, 1.1F)
					.texOffs(29, 227).addBox(-6.2F, -2.4F, -18.2F, 1.1F, 2.4F, 1.1F)
					.texOffs(7, 224).addBox(5.1F, -2.4F, -18.2F, 1.1F, 2.4F, 1.1F)
					.texOffs(44, 249).addBox(-6.2F, -2.4F, -15.8F, 1.1F, 2.4F, 1.1F)
					.texOffs(22, 246).addBox(5.1F, -2.4F, -15.8F, 1.1F, 2.4F, 1.1F)
					.texOffs(0, 243).addBox(-6.2F, -2.4F, -13.4F, 1.1F, 2.4F, 1.1F)
					.texOffs(37, 240).addBox(5.1F, -2.4F, -13.4F, 1.1F, 2.4F, 1.1F)
					.texOffs(15, 237).addBox(-6.2F, -2.4F, -11F, 1.1F, 2.4F, 1.1F)
					.texOffs(52, 234).addBox(5.1F, -2.4F, -11F, 1.1F, 2.4F, 1.1F)
					.texOffs(30, 231).addBox(-4F, -2.2F, -24.6F, 1.1F, 2.2F, 1.1F)
					.texOffs(8, 228).addBox(-2.2F, -2.2F, -24.6F, 1.1F, 2.2F, 1.1F)
					.texOffs(45, 225).addBox(-0.4F, -2.2F, -24.6F, 1.1F, 2.2F, 1.1F)
					.texOffs(23, 250).addBox(1.4F, -2.2F, -24.6F, 1.1F, 2.2F, 1.1F)
					.texOffs(1, 247).addBox(3.2F, -2.2F, -24.6F, 1.1F, 2.2F, 1.1F),
					PartPose.offset(0F, 0F, -1F));
		
				PartDefinition armL = torso.addOrReplaceChild("armL", CubeListBuilder.create()
					.texOffs(84, 29).addBox(-6F, -3F, -6F, 12F, 21F, 12F)
					.texOffs(33, 92).addBox(-7F, -4F, -7F, 14F, 7F, 14F),
					PartPose.offsetAndRotation(-22F, -27F, -3F, 0F, 0F, 0.1F));
		
				PartDefinition forearmL = armL.addOrReplaceChild("forearmL", CubeListBuilder.create()
					.texOffs(82, 60).addBox(-5.5F, -1F, -5.5F, 11F, 19F, 11F)
					.texOffs(67, 19).addBox(-6F, 2F, -6F, 12F, 8F, 12F),
					PartPose.offsetAndRotation(0F, 19F, 0F, -0.55F, 0F, 0F));
		
				PartDefinition handL = forearmL.addOrReplaceChild("handL", CubeListBuilder.create()
					.texOffs(108, 90).addBox(-4F, 0F, -4.5F, 8F, 5F, 9F)
					.texOffs(45, 28).addBox(-3.8F, 4F, -4.5F, 2.4F, 6F, 2.4F)
					.texOffs(82, 81).addBox(-0.8F, 4F, -4.5F, 2.4F, 6F, 2.4F)
					.texOffs(119, 134).addBox(2.2F, 4F, -4.5F, 2.4F, 6F, 2.4F)
					.texOffs(19, 248).addBox(-3.5F, 9.5F, -4.2F, 1.6F, 3.5F, 1.6F)
					.texOffs(56, 249).addBox(-0.5F, 9.5F, -4.2F, 1.6F, 3.5F, 1.6F)
					.texOffs(36, 224).addBox(2.5F, 9.5F, -4.2F, 1.6F, 3.5F, 1.6F),
					PartPose.offsetAndRotation(0F, 18F, 0F, -0.15F, 0F, 0F));
		
				PartDefinition armR = torso.addOrReplaceChild("armR", CubeListBuilder.create()
					.texOffs(107, 40).addBox(-6F, -3F, -6F, 12F, 21F, 12F)
					.texOffs(80, 55).addBox(-7F, -4F, -7F, 14F, 7F, 14F),
					PartPose.offsetAndRotation(22F, -27F, -3F, 0F, 0F, -0.1F));
		
				PartDefinition forearmR = armR.addOrReplaceChild("forearmR", CubeListBuilder.create()
					.texOffs(93, 59).addBox(-5.5F, -1F, -5.5F, 11F, 19F, 11F)
					.texOffs(90, 134).addBox(-6F, 2F, -6F, 12F, 8F, 12F),
					PartPose.offsetAndRotation(0F, 19F, 0F, -0.55F, 0F, 0F));
		
				PartDefinition handR = forearmR.addOrReplaceChild("handR", CubeListBuilder.create()
					.texOffs(89, 25).addBox(-4F, 0F, -4.5F, 8F, 5F, 9F)
					.texOffs(120, 110).addBox(-3.8F, 4F, -4.5F, 2.4F, 6F, 2.4F)
					.texOffs(157, 163).addBox(-0.8F, 4F, -4.5F, 2.4F, 6F, 2.4F)
					.texOffs(28, 49).addBox(2.2F, 4F, -4.5F, 2.4F, 6F, 2.4F)
					.texOffs(27, 233).addBox(-3.5F, 9.5F, -4.2F, 1.6F, 3.5F, 1.6F)
					.texOffs(7, 234).addBox(-0.5F, 9.5F, -4.2F, 1.6F, 3.5F, 1.6F)
					.texOffs(44, 235).addBox(2.5F, 9.5F, -4.2F, 1.6F, 3.5F, 1.6F),
					PartPose.offsetAndRotation(0F, 18F, 0F, -0.15F, 0F, 0F));
		
				PartDefinition thighL = pelvis.addOrReplaceChild("thighL", CubeListBuilder.create()
					.texOffs(66, 34).addBox(-10F, -4F, -10F, 20F, 28F, 20F)
					.texOffs(39, 111).addBox(-9F, -2F, 6F, 18F, 18F, 6F),
					PartPose.offsetAndRotation(-14F, 5F, 1F, -0.22F, 0F, 0F));
		
				PartDefinition shinL = thighL.addOrReplaceChild("shinL", CubeListBuilder.create()
					.texOffs(44, 11).addBox(-8F, 0F, -8F, 16F, 21F, 16F)
					.texOffs(129, 115).addBox(-6F, -3F, -10.5F, 12F, 6F, 4F),
					PartPose.offsetAndRotation(0F, 22F, -1F, 0.42F, 0F, 0F));
		
				PartDefinition footL = shinL.addOrReplaceChild("footL", CubeListBuilder.create()
					.texOffs(78, 150).addBox(-9F, 0F, -11F, 18F, 5F, 20F)
					.texOffs(105, 85).addBox(-8.1F, 0.5F, -17F, 4.2F, 4.5F, 6F)
					.texOffs(16, 237).addBox(-7.2F, 2F, -20.5F, 2.4F, 2.6F, 3.5F)
					.texOffs(24, 26).addBox(-2.1F, 0.5F, -17F, 4.2F, 4.5F, 6F)
					.texOffs(38, 243).addBox(-1.2F, 2F, -20.5F, 2.4F, 2.6F, 3.5F)
					.texOffs(98, 132).addBox(3.9F, 0.5F, -17F, 4.2F, 4.5F, 6F)
					.texOffs(8, 224).addBox(4.8F, 2F, -20.5F, 2.4F, 2.6F, 3.5F)
					.texOffs(57, 145).addBox(-2F, 1F, 7F, 4F, 4F, 4F),
					PartPose.offsetAndRotation(0F, 20F, 0F, -0.2F, 0F, 0F));
		
				PartDefinition thighR = pelvis.addOrReplaceChild("thighR", CubeListBuilder.create()
					.texOffs(30, 30).addBox(-10F, -4F, -10F, 20F, 28F, 20F)
					.texOffs(99, 139).addBox(-9F, -2F, 6F, 18F, 18F, 6F),
					PartPose.offsetAndRotation(14F, 5F, 1F, -0.22F, 0F, 0F));
		
				PartDefinition shinR = thighR.addOrReplaceChild("shinR", CubeListBuilder.create()
					.texOffs(40, 91).addBox(-8F, 0F, -8F, 16F, 21F, 16F)
					.texOffs(141, 87).addBox(-6F, -3F, -10.5F, 12F, 6F, 4F),
					PartPose.offsetAndRotation(0F, 22F, -1F, 0.42F, 0F, 0F));
		
				PartDefinition footR = shinR.addOrReplaceChild("footR", CubeListBuilder.create()
					.texOffs(22, 31).addBox(-9F, 0F, -11F, 18F, 5F, 20F)
					.texOffs(84, 61).addBox(-8.1F, 0.5F, -17F, 4.2F, 4.5F, 6F)
					.texOffs(44, 248).addBox(-7.2F, 2F, -20.5F, 2.4F, 2.6F, 3.5F)
					.texOffs(3, 2).addBox(-2.1F, 0.5F, -17F, 4.2F, 4.5F, 6F)
					.texOffs(14, 229).addBox(-1.2F, 2F, -20.5F, 2.4F, 2.6F, 3.5F)
					.texOffs(77, 108).addBox(3.9F, 0.5F, -17F, 4.2F, 4.5F, 6F)
					.texOffs(36, 235).addBox(4.8F, 2F, -20.5F, 2.4F, 2.6F, 3.5F)
					.texOffs(21, 109).addBox(-2F, 1F, 7F, 4F, 4F, 4F),
					PartPose.offsetAndRotation(0F, 20F, 0F, -0.2F, 0F, 0F));
		
				PartDefinition tail0 = pelvis.addOrReplaceChild("tail0", CubeListBuilder.create()
					.texOffs(18, 78).addBox(-10F, -8F, 0F, 20F, 16F, 18F),
					PartPose.offsetAndRotation(0F, 0F, 12F, -0.26F, 0F, 0F));
		
				PartDefinition tail1 = tail0.addOrReplaceChild("tail1", CubeListBuilder.create()
					.texOffs(95, 47).addBox(-9F, -7F, 0F, 18F, 14F, 18F),
					PartPose.offsetAndRotation(0F, 0F, 18F, -0.14F, 0F, 0F));
		
				PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
					.texOffs(80, 16).addBox(-8F, -6F, 0F, 16F, 12F, 18F),
					PartPose.offsetAndRotation(0F, 0F, 18F, -0.06F, 0F, 0F));
		
				PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
					.texOffs(73, 133).addBox(-7F, -5F, 0F, 14F, 10F, 18F),
					PartPose.offset(0F, 0F, 18F));
		
				PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create()
					.texOffs(74, 145).addBox(-6F, -4.5F, 0F, 12F, 9F, 18F),
					PartPose.offsetAndRotation(0F, 0F, 18F, 0.03F, 0F, 0F));
		
				PartDefinition tail5 = tail4.addOrReplaceChild("tail5", CubeListBuilder.create()
					.texOffs(11, 116).addBox(-4.5F, -3.5F, 0F, 9F, 7F, 18F),
					PartPose.offsetAndRotation(0F, 0F, 18F, 0.05F, 0F, 0F));
		
				PartDefinition tail6 = tail5.addOrReplaceChild("tail6", CubeListBuilder.create()
					.texOffs(84, 5).addBox(-3F, -2.5F, 0F, 6F, 5F, 16F),
					PartPose.offsetAndRotation(0F, 0F, 18F, 0.06F, 0F, 0F));
		
				PartDefinition plateT0 = torso.addOrReplaceChild("plateT0", CubeListBuilder.create()
					.texOffs(148, 203).addBox(-1.5F, -5F, 0F, 3F, 10F, 7.44F)
					.texOffs(121, 202).addBox(-1.5F, -3.4F, 7.44F, 3F, 6.8F, 3.12F)
					.texOffs(97, 245).addBox(-1.5F, -1.6F, 10.56F, 3F, 3.2F, 1.68F),
					PartPose.offsetAndRotation(0F, -27F, 10.5F, 0.55F, 0F, 0F));
		
				PartDefinition plateTL0 = torso.addOrReplaceChild("plateTL0", CubeListBuilder.create()
					.texOffs(140, 220).addBox(-1.5F, -3.5F, 0F, 3F, 7F, 4.836F)
					.texOffs(98, 231).addBox(-1.5F, -2.38F, 4.836F, 3F, 4.76F, 2.028F)
					.texOffs(143, 242).addBox(-1.5F, -1.12F, 6.864F, 3F, 2.24F, 1.092F),
					PartPose.offsetAndRotation(-9F, -26F, 9.5F, 0.45F, -0.55F, 0F));
		
				PartDefinition plateTR0 = torso.addOrReplaceChild("plateTR0", CubeListBuilder.create()
					.texOffs(123, 243).addBox(-1.5F, -3.5F, 0F, 3F, 7F, 4.836F)
					.texOffs(140, 244).addBox(-1.5F, -2.38F, 4.836F, 3F, 4.76F, 2.028F)
					.texOffs(112, 249).addBox(-1.5F, -1.12F, 6.864F, 3F, 2.24F, 1.092F),
					PartPose.offsetAndRotation(9F, -26F, 9.5F, 0.45F, 0.55F, 0F));
		
				PartDefinition plateT1 = torso.addOrReplaceChild("plateT1", CubeListBuilder.create()
					.texOffs(104, 176).addBox(-1.5F, -7F, 0F, 3F, 14F, 12.4F)
					.texOffs(155, 229).addBox(-1.5F, -4.76F, 12.4F, 3F, 9.52F, 5.2F)
					.texOffs(152, 188).addBox(-1.5F, -2.24F, 17.6F, 3F, 4.48F, 2.8F),
					PartPose.offsetAndRotation(0F, -19F, 10.5F, 0.55F, 0F, 0F));
		
				PartDefinition plateTL1 = torso.addOrReplaceChild("plateTL1", CubeListBuilder.create()
					.texOffs(115, 219).addBox(-1.5F, -4.9F, 0F, 3F, 9.8F, 8.06F)
					.texOffs(96, 240).addBox(-1.5F, -3.332F, 8.06F, 3F, 6.664F, 3.38F)
					.texOffs(121, 206).addBox(-1.5F, -1.568F, 11.44F, 3F, 3.136F, 1.82F),
					PartPose.offsetAndRotation(-9F, -18F, 9.5F, 0.45F, -0.55F, 0F));
		
				PartDefinition plateTR1 = torso.addOrReplaceChild("plateTR1", CubeListBuilder.create()
					.texOffs(112, 192).addBox(-1.5F, -4.9F, 0F, 3F, 9.8F, 8.06F)
					.texOffs(140, 192).addBox(-1.5F, -3.332F, 8.06F, 3F, 6.664F, 3.38F)
					.texOffs(162, 215).addBox(-1.5F, -1.568F, 11.44F, 3F, 3.136F, 1.82F),
					PartPose.offsetAndRotation(9F, -18F, 9.5F, 0.45F, 0.55F, 0F));
		
				PartDefinition plateT2 = torso.addOrReplaceChild("plateT2", CubeListBuilder.create()
					.texOffs(135, 193).addBox(-1.5F, -8F, 0F, 3F, 16F, 14.88F)
					.texOffs(152, 218).addBox(-1.5F, -5.44F, 14.88F, 3F, 10.88F, 6.24F)
					.texOffs(154, 194).addBox(-1.5F, -2.56F, 21.12F, 3F, 5.12F, 3.36F),
					PartPose.offsetAndRotation(0F, -10F, 10.5F, 0.55F, 0F, 0F));
		
				PartDefinition plateTL2 = torso.addOrReplaceChild("plateTL2", CubeListBuilder.create()
					.texOffs(112, 209).addBox(-1.5F, -5.6F, 0F, 3F, 11.2F, 9.672F)
					.texOffs(122, 207).addBox(-1.5F, -3.808F, 9.672F, 3F, 7.616F, 4.056F)
					.texOffs(111, 186).addBox(-1.5F, -1.792F, 13.728F, 3F, 3.584F, 2.184F),
					PartPose.offsetAndRotation(-9F, -9F, 9.5F, 0.45F, -0.55F, 0F));
		
				PartDefinition plateTR2 = torso.addOrReplaceChild("plateTR2", CubeListBuilder.create()
					.texOffs(115, 191).addBox(-1.5F, -5.6F, 0F, 3F, 11.2F, 9.672F)
					.texOffs(103, 230).addBox(-1.5F, -3.808F, 9.672F, 3F, 7.616F, 4.056F)
					.texOffs(153, 197).addBox(-1.5F, -1.792F, 13.728F, 3F, 3.584F, 2.184F),
					PartPose.offsetAndRotation(9F, -9F, 9.5F, 0.45F, 0.55F, 0F));
		
				PartDefinition plateT3 = torso.addOrReplaceChild("plateT3", CubeListBuilder.create()
					.texOffs(115, 180).addBox(-1.5F, -6F, 0F, 3F, 12F, 11.16F)
					.texOffs(105, 234).addBox(-1.5F, -4.08F, 11.16F, 3F, 8.16F, 4.68F)
					.texOffs(138, 242).addBox(-1.5F, -1.92F, 15.84F, 3F, 3.84F, 2.52F),
					PartPose.offsetAndRotation(0F, -1F, 10.5F, 0.55F, 0F, 0F));
		
				PartDefinition plateTL3 = torso.addOrReplaceChild("plateTL3", CubeListBuilder.create()
					.texOffs(137, 179).addBox(-1.5F, -4.2F, 0F, 3F, 8.4F, 7.254F)
					.texOffs(159, 209).addBox(-1.5F, -2.856F, 7.254F, 3F, 5.712F, 3.042F)
					.texOffs(157, 185).addBox(-1.5F, -1.344F, 10.296F, 3F, 2.688F, 1.638F),
					PartPose.offsetAndRotation(-9F, 0F, 9.5F, 0.45F, -0.55F, 0F));
		
				PartDefinition plateTR3 = torso.addOrReplaceChild("plateTR3", CubeListBuilder.create()
					.texOffs(130, 210).addBox(-1.5F, -4.2F, 0F, 3F, 8.4F, 7.254F)
					.texOffs(136, 226).addBox(-1.5F, -2.856F, 7.254F, 3F, 5.712F, 3.042F)
					.texOffs(128, 194).addBox(-1.5F, -1.344F, 10.296F, 3F, 2.688F, 1.638F),
					PartPose.offsetAndRotation(9F, 0F, 9.5F, 0.45F, 0.55F, 0F));
		
				PartDefinition plateP0 = pelvis.addOrReplaceChild("plateP0", CubeListBuilder.create()
					.texOffs(127, 209).addBox(-1.5F, -7F, 0F, 3F, 14F, 9.92F)
					.texOffs(157, 234).addBox(-1.5F, -4.76F, 9.92F, 3F, 9.52F, 4.16F)
					.texOffs(114, 208).addBox(-1.5F, -2.24F, 14.08F, 3F, 4.48F, 2.24F),
					PartPose.offsetAndRotation(0F, -5F, 10.5F, 0.55F, 0F, 0F));
		
				PartDefinition plateP1L = pelvis.addOrReplaceChild("plateP1L", CubeListBuilder.create()
					.texOffs(99, 208).addBox(-1.5F, -4.5F, 0F, 3F, 9F, 6.2F)
					.texOffs(137, 189).addBox(-1.5F, -3.06F, 6.2F, 3F, 6.12F, 2.6F)
					.texOffs(126, 212).addBox(-1.5F, -1.44F, 8.8F, 3F, 2.88F, 1.4F),
					PartPose.offsetAndRotation(-8F, -3F, 10F, 0.45F, -0.55F, 0F));
		
				PartDefinition plateP1R = pelvis.addOrReplaceChild("plateP1R", CubeListBuilder.create()
					.texOffs(149, 239).addBox(-1.5F, -4.5F, 0F, 3F, 9F, 6.2F)
					.texOffs(112, 206).addBox(-1.5F, -3.06F, 6.2F, 3F, 6.12F, 2.6F)
					.texOffs(166, 221).addBox(-1.5F, -1.44F, 8.8F, 3F, 2.88F, 1.4F),
					PartPose.offsetAndRotation(8F, -3F, 10F, 0.45F, 0.55F, 0F));
		
				PartDefinition plateN0 = neck.addOrReplaceChild("plateN0", CubeListBuilder.create()
					.texOffs(100, 197).addBox(-1.5F, -3.5F, 0F, 3F, 7F, 5.58F)
					.texOffs(134, 243).addBox(-1.5F, -2.38F, 5.58F, 3F, 4.76F, 2.34F)
					.texOffs(135, 188).addBox(-1.5F, -1.12F, 7.92F, 3F, 2.24F, 1.26F),
					PartPose.offsetAndRotation(0F, -4F, 7F, 0.55F, 0F, 0F));
		
				PartDefinition plateK0 = tail0.addOrReplaceChild("plateK0", CubeListBuilder.create()
					.texOffs(139, 208).addBox(-1.5F, -7.5F, 0F, 3F, 15F, 13.64F)
					.texOffs(124, 226).addBox(-1.5F, -5.1F, 13.64F, 3F, 10.2F, 5.72F)
					.texOffs(125, 239).addBox(-1.5F, -2.4F, 19.36F, 3F, 4.8F, 3.08F),
					PartPose.offsetAndRotation(0F, -7F, 9F, 1.25F, 0F, 0F));
		
				PartDefinition plateKL0 = tail0.addOrReplaceChild("plateKL0", CubeListBuilder.create()
					.texOffs(133, 203).addBox(-1.5F, -5.25F, 0F, 3F, 10.5F, 8.457F)
					.texOffs(161, 237).addBox(-1.5F, -3.57F, 8.457F, 3F, 7.14F, 3.546F)
					.texOffs(164, 222).addBox(-1.5F, -1.68F, 12.003F, 3F, 3.36F, 1.91F),
					PartPose.offsetAndRotation(-7F, -6F, 9F, 1.2F, -0.35F, 0F));
		
				PartDefinition plateKR0 = tail0.addOrReplaceChild("plateKR0", CubeListBuilder.create()
					.texOffs(130, 179).addBox(-1.5F, -5.25F, 0F, 3F, 10.5F, 8.457F)
					.texOffs(140, 189).addBox(-1.5F, -3.57F, 8.457F, 3F, 7.14F, 3.546F)
					.texOffs(135, 233).addBox(-1.5F, -1.68F, 12.003F, 3F, 3.36F, 1.91F),
					PartPose.offsetAndRotation(7F, -6F, 9F, 1.2F, 0.35F, 0F));
		
				PartDefinition plateK1 = tail1.addOrReplaceChild("plateK1", CubeListBuilder.create()
					.texOffs(116, 176).addBox(-1.5F, -7F, 0F, 3F, 14F, 12.4F)
					.texOffs(104, 238).addBox(-1.5F, -4.76F, 12.4F, 3F, 9.52F, 5.2F)
					.texOffs(160, 212).addBox(-1.5F, -2.24F, 17.6F, 3F, 4.48F, 2.8F),
					PartPose.offsetAndRotation(0F, -6F, 9F, 1.25F, 0F, 0F));
		
				PartDefinition plateKL1 = tail1.addOrReplaceChild("plateKL1", CubeListBuilder.create()
					.texOffs(123, 221).addBox(-1.5F, -4.9F, 0F, 3F, 9.8F, 7.688F)
					.texOffs(130, 232).addBox(-1.5F, -3.332F, 7.688F, 3F, 6.664F, 3.224F)
					.texOffs(147, 200).addBox(-1.5F, -1.568F, 10.912F, 3F, 3.136F, 1.736F),
					PartPose.offsetAndRotation(-6F, -5F, 9F, 1.2F, -0.35F, 0F));
		
				PartDefinition plateKR1 = tail1.addOrReplaceChild("plateKR1", CubeListBuilder.create()
					.texOffs(118, 194).addBox(-1.5F, -4.9F, 0F, 3F, 9.8F, 7.688F)
					.texOffs(107, 181).addBox(-1.5F, -3.332F, 7.688F, 3F, 6.664F, 3.224F)
					.texOffs(118, 209).addBox(-1.5F, -1.568F, 10.912F, 3F, 3.136F, 1.736F),
					PartPose.offsetAndRotation(6F, -5F, 9F, 1.2F, 0.35F, 0F));
		
				PartDefinition plateK2 = tail2.addOrReplaceChild("plateK2", CubeListBuilder.create()
					.texOffs(99, 226).addBox(-1.5F, -6F, 0F, 3F, 12F, 10.54F)
					.texOffs(97, 224).addBox(-1.5F, -4.08F, 10.54F, 3F, 8.16F, 4.42F)
					.texOffs(120, 192).addBox(-1.5F, -1.92F, 14.96F, 3F, 3.84F, 2.38F),
					PartPose.offsetAndRotation(0F, -5F, 9F, 1.25F, 0F, 0F));
		
				PartDefinition plateKL2 = tail2.addOrReplaceChild("plateKL2", CubeListBuilder.create()
					.texOffs(106, 236).addBox(-1.5F, -4.2F, 0F, 3F, 8.4F, 6.535F)
					.texOffs(159, 217).addBox(-1.5F, -2.856F, 6.535F, 3F, 5.712F, 2.74F)
					.texOffs(100, 227).addBox(-1.5F, -1.344F, 9.275F, 3F, 2.688F, 1.476F),
					PartPose.offsetAndRotation(-5F, -4F, 9F, 1.2F, -0.35F, 0F));
		
				PartDefinition plateKR2 = tail2.addOrReplaceChild("plateKR2", CubeListBuilder.create()
					.texOffs(97, 200).addBox(-1.5F, -4.2F, 0F, 3F, 8.4F, 6.535F)
					.texOffs(134, 234).addBox(-1.5F, -2.856F, 6.535F, 3F, 5.712F, 2.74F)
					.texOffs(140, 236).addBox(-1.5F, -1.344F, 9.275F, 3F, 2.688F, 1.476F),
					PartPose.offsetAndRotation(5F, -4F, 9F, 1.2F, 0.35F, 0F));
		
				PartDefinition plateK3 = tail3.addOrReplaceChild("plateK3", CubeListBuilder.create()
					.texOffs(124, 194).addBox(-1.5F, -5F, 0F, 3F, 10F, 8.68F)
					.texOffs(125, 198).addBox(-1.5F, -3.4F, 8.68F, 3F, 6.8F, 3.64F)
					.texOffs(142, 236).addBox(-1.5F, -1.6F, 12.32F, 3F, 3.2F, 1.96F),
					PartPose.offsetAndRotation(0F, -4F, 9F, 1.25F, 0F, 0F));
		
				PartDefinition plateKL3 = tail3.addOrReplaceChild("plateKL3", CubeListBuilder.create()
					.texOffs(151, 204).addBox(-1.5F, -3.5F, 0F, 3F, 7F, 5.382F)
					.texOffs(113, 192).addBox(-1.5F, -2.38F, 5.382F, 3F, 4.76F, 2.257F)
					.texOffs(149, 189).addBox(-1.5F, -1.12F, 7.638F, 3F, 2.24F, 1.215F),
					PartPose.offsetAndRotation(-4F, -3F, 9F, 1.2F, -0.35F, 0F));
		
				PartDefinition plateKR3 = tail3.addOrReplaceChild("plateKR3", CubeListBuilder.create()
					.texOffs(136, 229).addBox(-1.5F, -3.5F, 0F, 3F, 7F, 5.382F)
					.texOffs(155, 207).addBox(-1.5F, -2.38F, 5.382F, 3F, 4.76F, 2.257F)
					.texOffs(118, 196).addBox(-1.5F, -1.12F, 7.638F, 3F, 2.24F, 1.215F),
					PartPose.offsetAndRotation(4F, -3F, 9F, 1.2F, 0.35F, 0F));
		
				PartDefinition plateK4 = tail4.addOrReplaceChild("plateK4", CubeListBuilder.create()
					.texOffs(121, 186).addBox(-1.5F, -4F, 0F, 3F, 8F, 6.82F)
					.texOffs(102, 231).addBox(-1.5F, -2.72F, 6.82F, 3F, 5.44F, 2.86F)
					.texOffs(125, 197).addBox(-1.5F, -1.28F, 9.68F, 3F, 2.56F, 1.54F),
					PartPose.offsetAndRotation(0F, -3.5F, 9F, 1.25F, 0F, 0F));
		
				PartDefinition plateK5 = tail5.addOrReplaceChild("plateK5", CubeListBuilder.create()
					.texOffs(112, 229).addBox(-1.5F, -3F, 0F, 3F, 6F, 4.96F)
					.texOffs(101, 230).addBox(-1.5F, -2.04F, 4.96F, 3F, 4.08F, 2.08F)
					.texOffs(127, 210).addBox(-1.5F, -0.96F, 7.04F, 3F, 1.92F, 1.12F),
					PartPose.offsetAndRotation(0F, -2.5F, 9F, 1.25F, 0F, 0F));
		
				PartDefinition plateK6 = tail6.addOrReplaceChild("plateK6", CubeListBuilder.create()
					.texOffs(131, 199).addBox(-1.5F, -2F, 0F, 3F, 4F, 3.1F)
					.texOffs(130, 237).addBox(-1.5F, -1.36F, 3.1F, 3F, 2.72F, 1.3F)
					.texOffs(129, 233).addBox(-1.5F, -0.64F, 4.4F, 3F, 1.28F, 0.7F),
					PartPose.offsetAndRotation(0F, -1.5F, 8F, 1.25F, 0F, 0F));

		return LayerDefinition.create(mesh, 256, 256);
	}


	public static LayerDefinition createMinusOneLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition pelvis = root.addOrReplaceChild("pelvis", CubeListBuilder.create()
					.texOffs(37, 53).addBox(-16F, -10F, -11F, 32F, 20F, 24F)
					.texOffs(74, 106).addBox(-14F, -6F, 9F, 28F, 14F, 8F)
					.texOffs(111, 13).addBox(-19F, -4F, -6F, 5F, 15F, 15F)
					.texOffs(12, 66).addBox(14F, -4F, -6F, 5F, 15F, 15F),
					PartPose.offset(0F, -26.853F, 0F));
		
				PartDefinition torso = pelvis.addOrReplaceChild("torso", CubeListBuilder.create()
					.texOffs(5, 129).addBox(-17F, -14F, -12F, 34F, 16F, 24F)
					.texOffs(32, 64).addBox(-21F, -34F, -13F, 42F, 22F, 27F)
					.texOffs(1, 69).addBox(-14F, -40F, -7F, 28F, 8F, 17F)
					.texOffs(176, 216).addBox(-10F, -13F, -13.2F, 20F, 14F, 1.2F)
					.texOffs(190, 233).addBox(-12F, -33F, -14.2F, 24F, 18F, 1.2F)
					.texOffs(114, 80).addBox(-26F, -34F, -8F, 9F, 11F, 15F)
					.texOffs(23, 133).addBox(17F, -34F, -8F, 9F, 11F, 15F)
					.texOffs(118, 126).addBox(-5.981F, -16.478F, -13.812F, 3.141F, 2.512F, 3.141F)
					.texOffs(151, 5).addBox(0.415F, -27.267F, -15.3F, 2.748F, 2.198F, 2.748F)
					.texOffs(29, 62).addBox(-8.685F, -21.155F, -14.063F, 3.102F, 2.482F, 3.102F)
					.texOffs(60, 111).addBox(-11.089F, -16.378F, -15.147F, 2.534F, 2.027F, 2.534F)
					.texOffs(115, 8).addBox(-6.656F, -22.406F, -14.09F, 4.065F, 3.252F, 4.065F)
					.texOffs(146, 56).addBox(-12.206F, -16.487F, -13.699F, 3.563F, 2.851F, 3.563F)
					.texOffs(18, 109).addBox(-1.904F, -31.709F, -13.585F, 3.497F, 2.798F, 3.497F)
					.texOffs(63, 162).addBox(7.964F, -23.267F, -14.018F, 3.774F, 3.019F, 3.774F)
					.texOffs(108, 58).addBox(9.647F, -23.125F, -15.362F, 4.469F, 3.575F, 4.469F)
					.texOffs(133, 99).addBox(-2.678F, -29.545F, -14.236F, 3.565F, 2.852F, 3.565F)
					.texOffs(14, 158).addBox(16.231F, -19.789F, 1.626F, 3.934F, 3.147F, 3.934F)
					.texOffs(61, 43).addBox(1.887F, -31.214F, -2.828F, 4.32F, 3.456F, 4.32F)
					.texOffs(83, 89).addBox(-20.05F, -19.515F, 2.372F, 3.651F, 2.92F, 3.651F)
					.texOffs(105, 135).addBox(-9.85F, -27.535F, 1.567F, 2.818F, 2.255F, 2.818F)
					.texOffs(8, 34).addBox(8.649F, -30.913F, -4.357F, 4.127F, 3.301F, 4.127F)
					.texOffs(9, 63).addBox(-17.488F, -27.143F, -0.592F, 2.541F, 2.033F, 2.541F),
					PartPose.offsetAndRotation(0F, -9F, -1F, 0.32F, 0F, 0F));
		
				PartDefinition neck = torso.addOrReplaceChild("neck", CubeListBuilder.create()
					.texOffs(76, 64).addBox(-10F, -12F, -10F, 20F, 14F, 20F)
					.texOffs(189, 195).addBox(-6F, -11F, -11F, 12F, 12F, 1.2F),
					PartPose.offsetAndRotation(0F, -36F, -5F, -0.42F, 0F, 0F));
		
				PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create()
					.texOffs(30, 120).addBox(-9F, -12F, -12F, 18F, 13F, 16F)
					.texOffs(85, 113).addBox(-8F, -9F, -24F, 16F, 10F, 13F)
					.texOffs(80, 56).addBox(-5F, -11F, -23F, 10F, 3F, 9F)
					.texOffs(85, 139).addBox(-11F, -14F, -15F, 7F, 5F, 10F)
					.texOffs(122, 31).addBox(4F, -14F, -15F, 7F, 5F, 10F)
					.texOffs(79, 106).addBox(-11F, -5F, -11F, 3F, 8F, 9F)
					.texOffs(116, 0).addBox(8F, -5F, -11F, 3F, 8F, 9F)
					.texOffs(19, 202).addBox(-4F, -8F, -24.6F, 2F, 1.5F, 1F)
					.texOffs(56, 210).addBox(2F, -8F, -24.6F, 2F, 1.5F, 1F)
					.texOffs(81, 250).addBox(-9.6F, -8F, -16F, 1.2F, 2F, 3F)
					.texOffs(72, 248).addBox(8.4F, -8F, -16F, 1.2F, 2F, 3F)
					.texOffs(38, 207).addBox(-9.6F, -4F, -2F, 1.2F, 3F, 3F)
					.texOffs(75, 176).addBox(8.4F, -4F, -2F, 1.2F, 3F, 3F)
					.texOffs(7, 193).addBox(-7.5F, 1F, -23F, 15F, 0.8F, 21F)
					.texOffs(4, 234).addBox(-8F, 1F, -23F, 1.4F, 3.2F, 1.3F)
					.texOffs(41, 233).addBox(6.6F, 1F, -23F, 1.4F, 3.2F, 1.3F)
					.texOffs(20, 244).addBox(-8F, 1F, -21.1F, 1.4F, 4F, 1.3F)
					.texOffs(57, 245).addBox(6.6F, 1F, -21.1F, 1.4F, 4F, 1.3F)
					.texOffs(36, 243).addBox(-8F, 1F, -19.2F, 1.4F, 4.8F, 1.3F)
					.texOffs(15, 246).addBox(6.6F, 1F, -19.2F, 1.4F, 4.8F, 1.3F)
					.texOffs(52, 228).addBox(-8F, 1F, -17.3F, 1.4F, 3.2F, 1.3F)
					.texOffs(31, 227).addBox(6.6F, 1F, -17.3F, 1.4F, 3.2F, 1.3F)
					.texOffs(10, 224).addBox(-8F, 1F, -15.4F, 1.4F, 4F, 1.3F)
					.texOffs(47, 225).addBox(6.6F, 1F, -15.4F, 1.4F, 4F, 1.3F)
					.texOffs(26, 236).addBox(-8F, 1F, -13.5F, 1.4F, 4.8F, 1.3F)
					.texOffs(5, 239).addBox(6.6F, 1F, -13.5F, 1.4F, 4.8F, 1.3F)
					.texOffs(42, 249).addBox(-8F, 1F, -11.6F, 1.4F, 3.2F, 1.3F)
					.texOffs(21, 248).addBox(6.6F, 1F, -11.6F, 1.4F, 3.2F, 1.3F)
					.texOffs(0, 230).addBox(-8F, 1F, -9.7F, 1.4F, 4F, 1.3F)
					.texOffs(37, 231).addBox(6.6F, 1F, -9.7F, 1.4F, 4F, 1.3F)
					.texOffs(16, 245).addBox(-6.2F, 1F, -24.2F, 1.4F, 3.6F, 1.3F)
					.texOffs(53, 233).addBox(-4F, 1F, -24.2F, 1.4F, 4.6F, 1.3F)
					.texOffs(32, 243).addBox(-1.8F, 1F, -24.2F, 1.4F, 3.6F, 1.3F)
					.texOffs(11, 235).addBox(0.4F, 1F, -24.2F, 1.4F, 4.6F, 1.3F)
					.texOffs(48, 241).addBox(2.6F, 1F, -24.2F, 1.4F, 3.6F, 1.3F)
					.texOffs(27, 237).addBox(4.8F, 1F, -24.2F, 1.4F, 4.6F, 1.3F),
					PartPose.offsetAndRotation(0F, -11F, -2F, 0.22F, 0F, 0F));
		
				PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create()
					.texOffs(90, 94).addBox(-8F, 0F, -24F, 16F, 5F, 23F)
					.texOffs(48, 23).addBox(-6.5F, 1.5F, -27F, 13F, 4F, 3.5F)
					.texOffs(5, 189).addBox(-7.2F, -0.8F, -22F, 14.4F, 0.9F, 20F)
					.texOffs(16, 241).addBox(-7.4F, -2.6F, -24F, 1.3F, 2.6F, 1.2F)
					.texOffs(53, 238).addBox(6.1F, -2.6F, -24F, 1.3F, 2.6F, 1.2F)
					.texOffs(31, 234).addBox(-7.4F, -3.3F, -21.5F, 1.3F, 3.3F, 1.2F)
					.texOffs(9, 233).addBox(6.1F, -3.3F, -21.5F, 1.3F, 3.3F, 1.2F)
					.texOffs(46, 245).addBox(-7.4F, -4F, -19F, 1.3F, 4F, 1.2F)
					.texOffs(24, 246).addBox(6.1F, -4F, -19F, 1.3F, 4F, 1.2F)
					.texOffs(2, 251).addBox(-7.4F, -2.6F, -16.5F, 1.3F, 2.6F, 1.2F)
					.texOffs(39, 248).addBox(6.1F, -2.6F, -16.5F, 1.3F, 2.6F, 1.2F)
					.texOffs(17, 228).addBox(-7.4F, -3.3F, -14F, 1.3F, 3.3F, 1.2F)
					.texOffs(54, 227).addBox(6.1F, -3.3F, -14F, 1.3F, 3.3F, 1.2F)
					.texOffs(32, 225).addBox(-7.4F, -4F, -11.5F, 1.3F, 4F, 1.2F)
					.texOffs(10, 226).addBox(6.1F, -4F, -11.5F, 1.3F, 4F, 1.2F)
					.texOffs(47, 233).addBox(-7.4F, -2.6F, -9F, 1.3F, 2.6F, 1.2F)
					.texOffs(25, 230).addBox(6.1F, -2.6F, -9F, 1.3F, 2.6F, 1.2F)
					.texOffs(3, 249).addBox(-5F, -3F, -26.2F, 1.3F, 3F, 1.2F)
					.texOffs(40, 248).addBox(-2.6F, -3F, -26.2F, 1.3F, 3F, 1.2F)
					.texOffs(18, 247).addBox(-0.2F, -3F, -26.2F, 1.3F, 3F, 1.2F)
					.texOffs(55, 246).addBox(2.2F, -3F, -26.2F, 1.3F, 3F, 1.2F)
					.texOffs(33, 245).addBox(4.6F, -3F, -26.2F, 1.3F, 3F, 1.2F),
					PartPose.offset(0F, 0F, -1F));
		
				PartDefinition armL = torso.addOrReplaceChild("armL", CubeListBuilder.create()
					.texOffs(16, 44).addBox(-7F, -3F, -7F, 14F, 22F, 14F)
					.texOffs(45, 5).addBox(-8F, -4F, -8F, 16F, 8F, 16F)
					.texOffs(50, 10).addBox(-5.674F, 13.585F, -7.982F, 2.785F, 2.228F, 2.785F)
					.texOffs(49, 147).addBox(-5.396F, 10.996F, -4.733F, 4.475F, 3.58F, 4.475F),
					PartPose.offsetAndRotation(-26F, -28F, -3F, 0F, 0F, 0.1F));
		
				PartDefinition forearmL = armL.addOrReplaceChild("forearmL", CubeListBuilder.create()
					.texOffs(76, 124).addBox(-6F, -1F, -6F, 12F, 20F, 12F)
					.texOffs(93, 1).addBox(-6.5F, 2F, -6.5F, 13F, 9F, 13F),
					PartPose.offsetAndRotation(0F, 20F, 0F, -0.55F, 0F, 0F));
		
				PartDefinition handL = forearmL.addOrReplaceChild("handL", CubeListBuilder.create()
					.texOffs(128, 53).addBox(-5F, 0F, -5.5F, 10F, 6F, 11F)
					.texOffs(71, 55).addBox(-4.8F, 5F, -5.2F, 3F, 7F, 3F)
					.texOffs(108, 108).addBox(-1.5F, 5F, -5.2F, 3F, 7F, 3F)
					.texOffs(145, 161).addBox(1.8F, 5F, -5.2F, 3F, 7F, 3F)
					.texOffs(42, 243).addBox(-4.4F, 11.5F, -4.9F, 1.8F, 4.5F, 1.8F)
					.texOffs(23, 246).addBox(-1F, 11.5F, -4.9F, 1.8F, 4.5F, 1.8F)
					.texOffs(4, 224).addBox(2.4F, 11.5F, -4.9F, 1.8F, 4.5F, 1.8F),
					PartPose.offsetAndRotation(0F, 19F, 0F, -0.15F, 0F, 0F));
		
				PartDefinition armR = torso.addOrReplaceChild("armR", CubeListBuilder.create()
					.texOffs(17, 33).addBox(-7F, -3F, -7F, 14F, 22F, 14F)
					.texOffs(78, 86).addBox(-8F, -4F, -8F, 16F, 8F, 16F)
					.texOffs(131, 51).addBox(1.107F, 7.94F, 1.397F, 3.888F, 3.11F, 3.888F)
					.texOffs(32, 136).addBox(-6.855F, 12.21F, 0.473F, 4.196F, 3.357F, 4.196F),
					PartPose.offsetAndRotation(26F, -28F, -3F, 0F, 0F, -0.1F));
		
				PartDefinition forearmR = armR.addOrReplaceChild("forearmR", CubeListBuilder.create()
					.texOffs(45, 93).addBox(-6F, -1F, -6F, 12F, 20F, 12F)
					.texOffs(78, 74).addBox(-6.5F, 2F, -6.5F, 13F, 9F, 13F),
					PartPose.offsetAndRotation(0F, 20F, 0F, -0.55F, 0F, 0F));
		
				PartDefinition handR = forearmR.addOrReplaceChild("handR", CubeListBuilder.create()
					.texOffs(73, 106).addBox(-5F, 0F, -5.5F, 10F, 6F, 11F)
					.texOffs(60, 80).addBox(-4.8F, 5F, -5.2F, 3F, 7F, 3F)
					.texOffs(97, 133).addBox(-1.5F, 5F, -5.2F, 3F, 7F, 3F)
					.texOffs(134, 20).addBox(1.8F, 5F, -5.2F, 3F, 7F, 3F)
					.texOffs(19, 232).addBox(-4.4F, 11.5F, -4.9F, 1.8F, 4.5F, 1.8F)
					.texOffs(0, 235).addBox(-1F, 11.5F, -4.9F, 1.8F, 4.5F, 1.8F)
					.texOffs(37, 238).addBox(2.4F, 11.5F, -4.9F, 1.8F, 4.5F, 1.8F),
					PartPose.offsetAndRotation(0F, 19F, 0F, -0.15F, 0F, 0F));
		
				PartDefinition thighL = pelvis.addOrReplaceChild("thighL", CubeListBuilder.create()
					.texOffs(82, 120).addBox(-11F, -4F, -11F, 22F, 28F, 22F)
					.texOffs(39, 15).addBox(-10F, -2F, 7F, 20F, 18F, 6F)
					.texOffs(26, 100).addBox(3.635F, 2.108F, -12.398F, 4.281F, 3.425F, 4.281F)
					.texOffs(63, 153).addBox(-1.697F, 17.407F, -11.631F, 4.265F, 3.412F, 4.265F)
					.texOffs(102, 134).addBox(-10.468F, 15.529F, -11.619F, 2.902F, 2.321F, 2.902F),
					PartPose.offsetAndRotation(-15F, 5F, 1F, -0.22F, 0F, 0F));
		
				PartDefinition shinL = thighL.addOrReplaceChild("shinL", CubeListBuilder.create()
					.texOffs(35, 5).addBox(-9F, 0F, -9F, 18F, 21F, 18F)
					.texOffs(120, 90).addBox(-6F, -3F, -12F, 12F, 7F, 4F),
					PartPose.offsetAndRotation(0F, 22F, -1F, 0.42F, 0F, 0F));
		
				PartDefinition footL = shinL.addOrReplaceChild("footL", CubeListBuilder.create()
					.texOffs(59, 113).addBox(-10F, 0F, -12F, 20F, 5F, 21F)
					.texOffs(77, 31).addBox(-8.8F, 0.5F, -18F, 4.6F, 4.5F, 6.5F)
					.texOffs(1, 243).addBox(-7.8F, 2F, -22F, 2.6F, 2.6F, 4F)
					.texOffs(151, 137).addBox(-2.3F, 0.5F, -18F, 4.6F, 4.5F, 6.5F)
					.texOffs(25, 224).addBox(-1.3F, 2F, -22F, 2.6F, 2.6F, 4F)
					.texOffs(72, 78).addBox(4.2F, 0.5F, -18F, 4.6F, 4.5F, 6.5F)
					.texOffs(49, 230).addBox(5.2F, 2F, -22F, 2.6F, 2.6F, 4F)
					.texOffs(154, 64).addBox(-2.5F, 1F, 8F, 5F, 4F, 4F),
					PartPose.offsetAndRotation(0F, 20F, 0F, -0.2F, 0F, 0F));
		
				PartDefinition thighR = pelvis.addOrReplaceChild("thighR", CubeListBuilder.create()
					.texOffs(21, 33).addBox(-11F, -4F, -11F, 22F, 28F, 22F)
					.texOffs(98, 50).addBox(-10F, -2F, 7F, 20F, 18F, 6F)
					.texOffs(62, 103).addBox(5.344F, 3.482F, -11.231F, 2.64F, 2.112F, 2.64F)
					.texOffs(54, 67).addBox(-5.909F, 3.222F, -12.188F, 3.701F, 2.96F, 3.701F)
					.texOffs(61, 79).addBox(-10.184F, 0.868F, -11.141F, 3.303F, 2.643F, 3.303F),
					PartPose.offsetAndRotation(15F, 5F, 1F, -0.22F, 0F, 0F));
		
				PartDefinition shinR = thighR.addOrReplaceChild("shinR", CubeListBuilder.create()
					.texOffs(70, 115).addBox(-9F, 0F, -9F, 18F, 21F, 18F)
					.texOffs(99, 60).addBox(-6F, -3F, -12F, 12F, 7F, 4F),
					PartPose.offsetAndRotation(0F, 22F, -1F, 0.42F, 0F, 0F));
		
				PartDefinition footR = shinR.addOrReplaceChild("footR", CubeListBuilder.create()
					.texOffs(50, 8).addBox(-10F, 0F, -12F, 20F, 5F, 21F)
					.texOffs(20, 1).addBox(-8.8F, 0.5F, -18F, 4.6F, 4.5F, 6.5F)
					.texOffs(6, 238).addBox(-7.8F, 2F, -22F, 2.6F, 2.6F, 4F)
					.texOffs(94, 107).addBox(-2.3F, 0.5F, -18F, 4.6F, 4.5F, 6.5F)
					.texOffs(30, 244).addBox(-1.3F, 2F, -22F, 2.6F, 2.6F, 4F)
					.texOffs(15, 48).addBox(4.2F, 0.5F, -18F, 4.6F, 4.5F, 6.5F)
					.texOffs(4, 225).addBox(5.2F, 2F, -22F, 2.6F, 2.6F, 4F)
					.texOffs(77, 19).addBox(-2.5F, 1F, 8F, 5F, 4F, 4F),
					PartPose.offsetAndRotation(0F, 20F, 0F, -0.2F, 0F, 0F));
		
				PartDefinition tail0 = pelvis.addOrReplaceChild("tail0", CubeListBuilder.create()
					.texOffs(48, 42).addBox(-13F, -10F, 0F, 26F, 20F, 18F)
					.texOffs(85, 125).addBox(3.165F, -9.614F, 5.333F, 3.899F, 3.12F, 3.899F)
					.texOffs(89, 133).addBox(2.143F, -10.318F, 12.125F, 3.672F, 2.937F, 3.672F),
					PartPose.offsetAndRotation(0F, 0F, 13F, -0.26F, 0F, 0F));
		
				PartDefinition tail1 = tail0.addOrReplaceChild("tail1", CubeListBuilder.create()
					.texOffs(81, 36).addBox(-11.5F, -8.5F, 0F, 23F, 17F, 18F)
					.texOffs(2, 70).addBox(-1.256F, -8.583F, 1.521F, 3.535F, 2.828F, 3.535F)
					.texOffs(39, 123).addBox(-4.299F, -8.571F, 3.045F, 3.579F, 2.863F, 3.579F),
					PartPose.offsetAndRotation(0F, 0F, 18F, -0.14F, 0F, 0F));
		
				PartDefinition tail2 = tail1.addOrReplaceChild("tail2", CubeListBuilder.create()
					.texOffs(50, 85).addBox(-10F, -7.5F, 0F, 20F, 15F, 18F)
					.texOffs(11, 13).addBox(-8.634F, -7.651F, 2.787F, 2.947F, 2.358F, 2.947F)
					.texOffs(150, 113).addBox(1.178F, -6.696F, 8.121F, 3.683F, 2.946F, 3.683F),
					PartPose.offsetAndRotation(0F, 0F, 18F, -0.06F, 0F, 0F));
		
				PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create()
					.texOffs(43, 79).addBox(-8.5F, -6F, 0F, 17F, 12F, 18F)
					.texOffs(133, 98).addBox(-7.831F, -5.606F, 9.944F, 4.24F, 3.392F, 4.24F)
					.texOffs(125, 7).addBox(-2.538F, -5.271F, 10.114F, 2.718F, 2.174F, 2.718F),
					PartPose.offset(0F, 0F, 18F));
		
				PartDefinition tail4 = tail3.addOrReplaceChild("tail4", CubeListBuilder.create()
					.texOffs(60, 128).addBox(-7F, -5F, 0F, 14F, 10F, 18F),
					PartPose.offsetAndRotation(0F, 0F, 18F, 0.03F, 0F, 0F));
		
				PartDefinition tail5 = tail4.addOrReplaceChild("tail5", CubeListBuilder.create()
					.texOffs(27, 71).addBox(-5.5F, -4F, 0F, 11F, 8F, 18F),
					PartPose.offsetAndRotation(0F, 0F, 18F, 0.05F, 0F, 0F));
		
				PartDefinition tail6 = tail5.addOrReplaceChild("tail6", CubeListBuilder.create()
					.texOffs(126, 58).addBox(-3.5F, -3F, 0F, 7F, 6F, 16F),
					PartPose.offsetAndRotation(0F, 0F, 18F, 0.06F, 0F, 0F));
		
				PartDefinition plateT0 = torso.addOrReplaceChild("plateT0", CubeListBuilder.create()
					.texOffs(138, 224).addBox(-1.75F, -5F, 0F, 3.5F, 10F, 6.72F)
					.texOffs(128, 224).addBox(-1.75F, -3.6F, 6.72F, 3.5F, 7.2F, 4.16F)
					.texOffs(113, 213).addBox(-1.75F, -2.2F, 10.88F, 3.5F, 4.4F, 3.2F)
					.texOffs(156, 250).addBox(-1.75F, -1F, 14.08F, 3.5F, 2F, 1.92F),
					PartPose.offsetAndRotation(0F, -29F, 12.5F, 0.55F, 0F, 0F));
		
				PartDefinition xp_plateT0 = plateT0.addOrReplaceChild("xp_plateT0", CubeListBuilder.create()
					.texOffs(111, 184).addBox(-1F, -4.5F, 4F, 2F, 2.4F, 14.4F)
					.texOffs(116, 228).addBox(-1F, 2F, 5.6F, 2F, 2.4F, 13.6F)
					.texOffs(111, 227).addBox(-1F, -0.5F, 11.2F, 2F, 2.2F, 8.8F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateTL0 = torso.addOrReplaceChild("plateTL0", CubeListBuilder.create()
					.texOffs(158, 202).addBox(-1.75F, -3.5F, 0F, 3.5F, 7F, 4.368F)
					.texOffs(111, 243).addBox(-1.75F, -2.52F, 4.368F, 3.5F, 5.04F, 2.704F)
					.texOffs(124, 200).addBox(-1.75F, -1.54F, 7.072F, 3.5F, 3.08F, 2.08F)
					.texOffs(119, 201).addBox(-1.75F, -0.7F, 9.152F, 3.5F, 1.4F, 1.248F),
					PartPose.offsetAndRotation(-10F, -28F, 11.5F, 0.45F, -0.55F, 0F));
		
				PartDefinition xp_plateTL0 = plateTL0.addOrReplaceChild("xp_plateTL0", CubeListBuilder.create()
					.texOffs(116, 210).addBox(-1F, -3.15F, 2.6F, 2F, 2.4F, 9.36F)
					.texOffs(101, 195).addBox(-1F, 1.4F, 3.64F, 2F, 2.4F, 8.84F)
					.texOffs(124, 220).addBox(-1F, -0.35F, 7.28F, 2F, 2.2F, 5.72F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateTR0 = torso.addOrReplaceChild("plateTR0", CubeListBuilder.create()
					.texOffs(97, 233).addBox(-1.75F, -3.5F, 0F, 3.5F, 7F, 4.368F)
					.texOffs(102, 182).addBox(-1.75F, -2.52F, 4.368F, 3.5F, 5.04F, 2.704F)
					.texOffs(111, 201).addBox(-1.75F, -1.54F, 7.072F, 3.5F, 3.08F, 2.08F)
					.texOffs(98, 187).addBox(-1.75F, -0.7F, 9.152F, 3.5F, 1.4F, 1.248F),
					PartPose.offsetAndRotation(10F, -28F, 11.5F, 0.45F, 0.55F, 0F));
		
				PartDefinition xp_plateTR0 = plateTR0.addOrReplaceChild("xp_plateTR0", CubeListBuilder.create()
					.texOffs(147, 241).addBox(-1F, -3.15F, 2.6F, 2F, 2.4F, 9.36F)
					.texOffs(128, 226).addBox(-1F, 1.4F, 3.64F, 2F, 2.4F, 8.84F)
					.texOffs(127, 231).addBox(-1F, -0.35F, 7.28F, 2F, 2.2F, 5.72F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateT1 = torso.addOrReplaceChild("plateT1", CubeListBuilder.create()
					.texOffs(126, 196).addBox(-1.75F, -6.5F, 0F, 3.5F, 13F, 10.92F)
					.texOffs(126, 193).addBox(-1.75F, -4.68F, 10.92F, 3.5F, 9.36F, 6.76F)
					.texOffs(134, 231).addBox(-1.75F, -2.86F, 17.68F, 3.5F, 5.72F, 5.2F)
					.texOffs(135, 181).addBox(-1.75F, -1.3F, 22.88F, 3.5F, 2.6F, 3.12F),
					PartPose.offsetAndRotation(0F, -21F, 12.5F, 0.55F, 0F, 0F));
		
				PartDefinition xp_plateT1 = plateT1.addOrReplaceChild("xp_plateT1", CubeListBuilder.create()
					.texOffs(118, 208).addBox(-1F, -5.85F, 6.5F, 2F, 2.4F, 23.4F)
					.texOffs(121, 191).addBox(-1F, 2.6F, 9.1F, 2F, 2.4F, 22.1F)
					.texOffs(116, 206).addBox(-1F, -0.65F, 18.2F, 2F, 2.2F, 14.3F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateTL1 = torso.addOrReplaceChild("plateTL1", CubeListBuilder.create()
					.texOffs(113, 196).addBox(-1.75F, -4.55F, 0F, 3.5F, 9.1F, 7.098F)
					.texOffs(140, 204).addBox(-1.75F, -3.276F, 7.098F, 3.5F, 6.552F, 4.394F)
					.texOffs(159, 185).addBox(-1.75F, -2.002F, 11.492F, 3.5F, 4.004F, 3.38F)
					.texOffs(122, 214).addBox(-1.75F, -0.91F, 14.872F, 3.5F, 1.82F, 2.028F),
					PartPose.offsetAndRotation(-10F, -20F, 11.5F, 0.45F, -0.55F, 0F));
		
				PartDefinition xp_plateTL1 = plateTL1.addOrReplaceChild("xp_plateTL1", CubeListBuilder.create()
					.texOffs(98, 193).addBox(-1F, -4.095F, 4.225F, 2F, 2.4F, 15.21F)
					.texOffs(103, 209).addBox(-1F, 1.82F, 5.915F, 2F, 2.4F, 14.365F)
					.texOffs(112, 205).addBox(-1F, -0.455F, 11.83F, 2F, 2.2F, 9.295F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateTR1 = torso.addOrReplaceChild("plateTR1", CubeListBuilder.create()
					.texOffs(140, 189).addBox(-1.75F, -4.55F, 0F, 3.5F, 9.1F, 7.098F)
					.texOffs(143, 230).addBox(-1.75F, -3.276F, 7.098F, 3.5F, 6.552F, 4.394F)
					.texOffs(154, 196).addBox(-1.75F, -2.002F, 11.492F, 3.5F, 4.004F, 3.38F)
					.texOffs(109, 205).addBox(-1.75F, -0.91F, 14.872F, 3.5F, 1.82F, 2.028F),
					PartPose.offsetAndRotation(10F, -20F, 11.5F, 0.45F, 0.55F, 0F));
		
				PartDefinition xp_plateTR1 = plateTR1.addOrReplaceChild("xp_plateTR1", CubeListBuilder.create()
					.texOffs(132, 192).addBox(-1F, -4.095F, 4.225F, 2F, 2.4F, 15.21F)
					.texOffs(127, 202).addBox(-1F, 1.82F, 5.915F, 2F, 2.4F, 14.365F)
					.texOffs(143, 236).addBox(-1F, -0.455F, 11.83F, 2F, 2.2F, 9.295F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateT2 = torso.addOrReplaceChild("plateT2", CubeListBuilder.create()
					.texOffs(127, 221).addBox(-1.75F, -7.5F, 0F, 3.5F, 15F, 13.44F)
					.texOffs(122, 202).addBox(-1.75F, -5.4F, 13.44F, 3.5F, 10.8F, 8.32F)
					.texOffs(107, 215).addBox(-1.75F, -3.3F, 21.76F, 3.5F, 6.6F, 6.4F)
					.texOffs(104, 184).addBox(-1.75F, -1.5F, 28.16F, 3.5F, 3F, 3.84F),
					PartPose.offsetAndRotation(0F, -12F, 12.5F, 0.55F, 0F, 0F));
		
				PartDefinition xp_plateT2 = plateT2.addOrReplaceChild("xp_plateT2", CubeListBuilder.create()
					.texOffs(103, 193).addBox(-1F, -6.75F, 8F, 2F, 2.4F, 28.8F)
					.texOffs(116, 194).addBox(-1F, 3F, 11.2F, 2F, 2.4F, 27.2F)
					.texOffs(115, 227).addBox(-1F, -0.75F, 22.4F, 2F, 2.2F, 17.6F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateTL2 = torso.addOrReplaceChild("plateTL2", CubeListBuilder.create()
					.texOffs(147, 220).addBox(-1.75F, -5.25F, 0F, 3.5F, 10.5F, 8.736F)
					.texOffs(141, 198).addBox(-1.75F, -3.78F, 8.736F, 3.5F, 7.56F, 5.408F)
					.texOffs(122, 230).addBox(-1.75F, -2.31F, 14.144F, 3.5F, 4.62F, 4.16F)
					.texOffs(151, 184).addBox(-1.75F, -1.05F, 18.304F, 3.5F, 2.1F, 2.496F),
					PartPose.offsetAndRotation(-10F, -11F, 11.5F, 0.45F, -0.55F, 0F));
		
				PartDefinition xp_plateTL2 = plateTL2.addOrReplaceChild("xp_plateTL2", CubeListBuilder.create()
					.texOffs(112, 218).addBox(-1F, -4.725F, 5.2F, 2F, 2.4F, 18.72F)
					.texOffs(97, 196).addBox(-1F, 2.1F, 7.28F, 2F, 2.4F, 17.68F)
					.texOffs(117, 232).addBox(-1F, -0.525F, 14.56F, 2F, 2.2F, 11.44F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateTR2 = torso.addOrReplaceChild("plateTR2", CubeListBuilder.create()
					.texOffs(131, 231).addBox(-1.75F, -5.25F, 0F, 3.5F, 10.5F, 8.736F)
					.texOffs(152, 234).addBox(-1.75F, -3.78F, 8.736F, 3.5F, 7.56F, 5.408F)
					.texOffs(125, 246).addBox(-1.75F, -2.31F, 14.144F, 3.5F, 4.62F, 4.16F)
					.texOffs(138, 180).addBox(-1.75F, -1.05F, 18.304F, 3.5F, 2.1F, 2.496F),
					PartPose.offsetAndRotation(10F, -11F, 11.5F, 0.45F, 0.55F, 0F));
		
				PartDefinition xp_plateTR2 = plateTR2.addOrReplaceChild("xp_plateTR2", CubeListBuilder.create()
					.texOffs(105, 183).addBox(-1F, -4.725F, 5.2F, 2F, 2.4F, 18.72F)
					.texOffs(116, 213).addBox(-1F, 2.1F, 7.28F, 2F, 2.4F, 17.68F)
					.texOffs(111, 207).addBox(-1F, -0.525F, 14.56F, 2F, 2.2F, 11.44F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateT3 = torso.addOrReplaceChild("plateT3", CubeListBuilder.create()
					.texOffs(146, 200).addBox(-1.75F, -6F, 0F, 3.5F, 12F, 10.08F)
					.texOffs(127, 230).addBox(-1.75F, -4.32F, 10.08F, 3.5F, 8.64F, 6.24F)
					.texOffs(131, 180).addBox(-1.75F, -2.64F, 16.32F, 3.5F, 5.28F, 4.8F)
					.texOffs(113, 187).addBox(-1.75F, -1.2F, 21.12F, 3.5F, 2.4F, 2.88F),
					PartPose.offsetAndRotation(0F, -3F, 12.5F, 0.55F, 0F, 0F));
		
				PartDefinition xp_plateT3 = plateT3.addOrReplaceChild("xp_plateT3", CubeListBuilder.create()
					.texOffs(106, 226).addBox(-1F, -5.4F, 6F, 2F, 2.4F, 21.6F)
					.texOffs(130, 180).addBox(-1F, 2.4F, 8.4F, 2F, 2.4F, 20.4F)
					.texOffs(104, 228).addBox(-1F, -0.6F, 16.8F, 2F, 2.2F, 13.2F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateTL3 = torso.addOrReplaceChild("plateTL3", CubeListBuilder.create()
					.texOffs(132, 223).addBox(-1.75F, -4.2F, 0F, 3.5F, 8.4F, 6.552F)
					.texOffs(158, 222).addBox(-1.75F, -3.024F, 6.552F, 3.5F, 6.048F, 4.056F)
					.texOffs(129, 228).addBox(-1.75F, -1.848F, 10.608F, 3.5F, 3.696F, 3.12F)
					.texOffs(124, 236).addBox(-1.75F, -0.84F, 13.728F, 3.5F, 1.68F, 1.872F),
					PartPose.offsetAndRotation(-10F, -2F, 11.5F, 0.45F, -0.55F, 0F));
		
				PartDefinition xp_plateTL3 = plateTL3.addOrReplaceChild("xp_plateTL3", CubeListBuilder.create()
					.texOffs(116, 177).addBox(-1F, -3.78F, 3.9F, 2F, 2.4F, 14.04F)
					.texOffs(130, 226).addBox(-1F, 1.68F, 5.46F, 2F, 2.4F, 13.26F)
					.texOffs(149, 211).addBox(-1F, -0.42F, 10.92F, 2F, 2.2F, 8.58F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateTR3 = torso.addOrReplaceChild("plateTR3", CubeListBuilder.create()
					.texOffs(96, 204).addBox(-1.75F, -4.2F, 0F, 3.5F, 8.4F, 6.552F)
					.texOffs(97, 179).addBox(-1.75F, -3.024F, 6.552F, 3.5F, 6.048F, 4.056F)
					.texOffs(124, 234).addBox(-1.75F, -1.848F, 10.608F, 3.5F, 3.696F, 3.12F)
					.texOffs(107, 227).addBox(-1.75F, -0.84F, 13.728F, 3.5F, 1.68F, 1.872F),
					PartPose.offsetAndRotation(10F, -2F, 11.5F, 0.45F, 0.55F, 0F));
		
				PartDefinition xp_plateTR3 = plateTR3.addOrReplaceChild("xp_plateTR3", CubeListBuilder.create()
					.texOffs(140, 233).addBox(-1F, -3.78F, 3.9F, 2F, 2.4F, 14.04F)
					.texOffs(144, 213).addBox(-1F, 1.68F, 5.46F, 2F, 2.4F, 13.26F)
					.texOffs(118, 237).addBox(-1F, -0.42F, 10.92F, 2F, 2.2F, 8.58F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateP0 = pelvis.addOrReplaceChild("plateP0", CubeListBuilder.create()
					.texOffs(123, 231).addBox(-1.75F, -7F, 0F, 3.5F, 14F, 9.24F)
					.texOffs(96, 180).addBox(-1.75F, -5.04F, 9.24F, 3.5F, 10.08F, 5.72F)
					.texOffs(137, 189).addBox(-1.75F, -3.08F, 14.96F, 3.5F, 6.16F, 4.4F)
					.texOffs(153, 190).addBox(-1.75F, -1.4F, 19.36F, 3.5F, 2.8F, 2.64F),
					PartPose.offsetAndRotation(0F, -5F, 11.5F, 0.55F, 0F, 0F));
		
				PartDefinition xp_plateP0 = plateP0.addOrReplaceChild("xp_plateP0", CubeListBuilder.create()
					.texOffs(127, 214).addBox(-1F, -6.3F, 5.5F, 2F, 2.4F, 19.8F)
					.texOffs(114, 212).addBox(-1F, 2.8F, 7.7F, 2F, 2.4F, 18.7F)
					.texOffs(129, 178).addBox(-1F, -0.7F, 15.4F, 2F, 2.2F, 12.1F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateP1L = pelvis.addOrReplaceChild("plateP1L", CubeListBuilder.create()
					.texOffs(108, 231).addBox(-1.75F, -4.5F, 0F, 3.5F, 9F, 5.46F)
					.texOffs(143, 179).addBox(-1.75F, -3.24F, 5.46F, 3.5F, 6.48F, 3.38F)
					.texOffs(107, 246).addBox(-1.75F, -1.98F, 8.84F, 3.5F, 3.96F, 2.6F)
					.texOffs(142, 209).addBox(-1.75F, -0.9F, 11.44F, 3.5F, 1.8F, 1.56F),
					PartPose.offsetAndRotation(-9F, -3F, 11F, 0.45F, -0.55F, 0F));
		
				PartDefinition xp_plateP1L = plateP1L.addOrReplaceChild("xp_plateP1L", CubeListBuilder.create()
					.texOffs(134, 183).addBox(-1F, -4.05F, 3.25F, 2F, 2.4F, 11.7F)
					.texOffs(97, 227).addBox(-1F, 1.8F, 4.55F, 2F, 2.4F, 11.05F)
					.texOffs(113, 234).addBox(-1F, -0.45F, 9.1F, 2F, 2.2F, 7.15F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateP1R = pelvis.addOrReplaceChild("plateP1R", CubeListBuilder.create()
					.texOffs(119, 212).addBox(-1.75F, -4.5F, 0F, 3.5F, 9F, 5.46F)
					.texOffs(138, 200).addBox(-1.75F, -3.24F, 5.46F, 3.5F, 6.48F, 3.38F)
					.texOffs(98, 179).addBox(-1.75F, -1.98F, 8.84F, 3.5F, 3.96F, 2.6F)
					.texOffs(125, 200).addBox(-1.75F, -0.9F, 11.44F, 3.5F, 1.8F, 1.56F),
					PartPose.offsetAndRotation(9F, -3F, 11F, 0.45F, 0.55F, 0F));
		
				PartDefinition xp_plateP1R = plateP1R.addOrReplaceChild("xp_plateP1R", CubeListBuilder.create()
					.texOffs(133, 229).addBox(-1F, -4.05F, 3.25F, 2F, 2.4F, 11.7F)
					.texOffs(144, 202).addBox(-1F, 1.8F, 4.55F, 2F, 2.4F, 11.05F)
					.texOffs(128, 185).addBox(-1F, -0.45F, 9.1F, 2F, 2.2F, 7.15F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateN0 = neck.addOrReplaceChild("plateN0", CubeListBuilder.create()
					.texOffs(99, 232).addBox(-1.75F, -4F, 0F, 3.5F, 8F, 4.62F)
					.texOffs(119, 234).addBox(-1.75F, -2.88F, 4.62F, 3.5F, 5.76F, 2.86F)
					.texOffs(146, 214).addBox(-1.75F, -1.76F, 7.48F, 3.5F, 3.52F, 2.2F)
					.texOffs(105, 236).addBox(-1.75F, -0.8F, 9.68F, 3.5F, 1.6F, 1.32F),
					PartPose.offsetAndRotation(0F, -4F, 8F, 0.55F, 0F, 0F));
		
				PartDefinition xp_plateN0 = plateN0.addOrReplaceChild("xp_plateN0", CubeListBuilder.create()
					.texOffs(100, 176).addBox(-1F, -3.6F, 2.75F, 2F, 2.4F, 9.9F)
					.texOffs(131, 221).addBox(-1F, 1.6F, 3.85F, 2F, 2.4F, 9.35F)
					.texOffs(132, 215).addBox(-1F, -0.4F, 7.7F, 2F, 2.2F, 6.05F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateK0 = tail0.addOrReplaceChild("plateK0", CubeListBuilder.create()
					.texOffs(127, 176).addBox(-1.75F, -8F, 0F, 3.5F, 16F, 10.92F)
					.texOffs(130, 196).addBox(-1.75F, -5.76F, 10.92F, 3.5F, 11.52F, 6.76F)
					.texOffs(153, 240).addBox(-1.75F, -3.52F, 17.68F, 3.5F, 7.04F, 5.2F)
					.texOffs(136, 244).addBox(-1.75F, -1.6F, 22.88F, 3.5F, 3.2F, 3.12F),
					PartPose.offsetAndRotation(0F, -9F, 9F, 1.25F, 0F, 0F));
		
				PartDefinition xp_plateK0 = plateK0.addOrReplaceChild("xp_plateK0", CubeListBuilder.create()
					.texOffs(121, 225).addBox(-1F, -7.2F, 6.5F, 2F, 2.4F, 23.4F)
					.texOffs(109, 229).addBox(-1F, 3.2F, 9.1F, 2F, 2.4F, 22.1F)
					.texOffs(99, 178).addBox(-1F, -0.8F, 18.2F, 2F, 2.2F, 14.3F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateKL0 = tail0.addOrReplaceChild("plateKL0", CubeListBuilder.create()
					.texOffs(116, 216).addBox(-1.75F, -5.6F, 0F, 3.5F, 11.2F, 6.77F)
					.texOffs(115, 223).addBox(-1.75F, -4.032F, 6.77F, 3.5F, 8.064F, 4.191F)
					.texOffs(160, 177).addBox(-1.75F, -2.464F, 10.962F, 3.5F, 4.928F, 3.224F)
					.texOffs(143, 219).addBox(-1.75F, -1.12F, 14.186F, 3.5F, 2.24F, 1.934F),
					PartPose.offsetAndRotation(-10F, -8F, 9F, 1.2F, -0.35F, 0F));
		
				PartDefinition xp_plateKL0 = plateKL0.addOrReplaceChild("xp_plateKL0", CubeListBuilder.create()
					.texOffs(134, 191).addBox(-1F, -5.04F, 4.03F, 2F, 2.4F, 14.508F)
					.texOffs(103, 181).addBox(-1F, 2.24F, 5.642F, 2F, 2.4F, 13.702F)
					.texOffs(106, 200).addBox(-1F, -0.56F, 11.284F, 2F, 2.2F, 8.866F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateKR0 = tail0.addOrReplaceChild("plateKR0", CubeListBuilder.create()
					.texOffs(139, 215).addBox(-1.75F, -5.6F, 0F, 3.5F, 11.2F, 6.77F)
					.texOffs(118, 192).addBox(-1.75F, -4.032F, 6.77F, 3.5F, 8.064F, 4.191F)
					.texOffs(155, 193).addBox(-1.75F, -2.464F, 10.962F, 3.5F, 4.928F, 3.224F)
					.texOffs(126, 215).addBox(-1.75F, -1.12F, 14.186F, 3.5F, 2.24F, 1.934F),
					PartPose.offsetAndRotation(10F, -8F, 9F, 1.2F, 0.35F, 0F));
		
				PartDefinition xp_plateKR0 = plateKR0.addOrReplaceChild("xp_plateKR0", CubeListBuilder.create()
					.texOffs(117, 184).addBox(-1F, -5.04F, 4.03F, 2F, 2.4F, 14.508F)
					.texOffs(122, 237).addBox(-1F, 2.24F, 5.642F, 2F, 2.4F, 13.702F)
					.texOffs(133, 231).addBox(-1F, -0.56F, 11.284F, 2F, 2.2F, 8.866F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateK1 = tail1.addOrReplaceChild("plateK1", CubeListBuilder.create()
					.texOffs(141, 197).addBox(-1.75F, -7.5F, 0F, 3.5F, 15F, 9.66F)
					.texOffs(140, 207).addBox(-1.75F, -5.4F, 9.66F, 3.5F, 10.8F, 5.98F)
					.texOffs(138, 186).addBox(-1.75F, -3.3F, 15.64F, 3.5F, 6.6F, 4.6F)
					.texOffs(157, 197).addBox(-1.75F, -1.5F, 20.24F, 3.5F, 3F, 2.76F),
					PartPose.offsetAndRotation(0F, -7.5F, 9F, 1.25F, 0F, 0F));
		
				PartDefinition xp_plateK1 = plateK1.addOrReplaceChild("xp_plateK1", CubeListBuilder.create()
					.texOffs(100, 184).addBox(-1F, -6.75F, 5.75F, 2F, 2.4F, 20.7F)
					.texOffs(105, 199).addBox(-1F, 3F, 8.05F, 2F, 2.4F, 19.55F)
					.texOffs(122, 240).addBox(-1F, -0.75F, 16.1F, 2F, 2.2F, 12.65F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateKL1 = tail1.addOrReplaceChild("plateKL1", CubeListBuilder.create()
					.texOffs(118, 210).addBox(-1.75F, -5.25F, 0F, 3.5F, 10.5F, 5.989F)
					.texOffs(146, 232).addBox(-1.75F, -3.78F, 5.989F, 3.5F, 7.56F, 3.708F)
					.texOffs(111, 217).addBox(-1.75F, -2.31F, 9.697F, 3.5F, 4.62F, 2.852F)
					.texOffs(161, 222).addBox(-1.75F, -1.05F, 12.549F, 3.5F, 2.1F, 1.711F),
					PartPose.offsetAndRotation(-8.5F, -6.5F, 9F, 1.2F, -0.35F, 0F));
		
				PartDefinition xp_plateKL1 = plateKL1.addOrReplaceChild("xp_plateKL1", CubeListBuilder.create()
					.texOffs(107, 235).addBox(-1F, -4.725F, 3.565F, 2F, 2.4F, 12.834F)
					.texOffs(124, 233).addBox(-1F, 2.1F, 4.991F, 2F, 2.4F, 12.121F)
					.texOffs(101, 195).addBox(-1F, -0.525F, 9.982F, 2F, 2.2F, 7.843F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateKR1 = tail1.addOrReplaceChild("plateKR1", CubeListBuilder.create()
					.texOffs(133, 203).addBox(-1.75F, -5.25F, 0F, 3.5F, 10.5F, 5.989F)
					.texOffs(145, 195).addBox(-1.75F, -3.78F, 5.989F, 3.5F, 7.56F, 3.708F)
					.texOffs(102, 228).addBox(-1.75F, -2.31F, 9.697F, 3.5F, 4.62F, 2.852F)
					.texOffs(144, 213).addBox(-1.75F, -1.05F, 12.549F, 3.5F, 2.1F, 1.711F),
					PartPose.offsetAndRotation(8.5F, -6.5F, 9F, 1.2F, 0.35F, 0F));
		
				PartDefinition xp_plateKR1 = plateKR1.addOrReplaceChild("xp_plateKR1", CubeListBuilder.create()
					.texOffs(116, 222).addBox(-1F, -4.725F, 3.565F, 2F, 2.4F, 12.834F)
					.texOffs(128, 214).addBox(-1F, 2.1F, 4.991F, 2F, 2.4F, 12.121F)
					.texOffs(120, 221).addBox(-1F, -0.525F, 9.982F, 2F, 2.2F, 7.843F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateK2 = tail2.addOrReplaceChild("plateK2", CubeListBuilder.create()
					.texOffs(141, 177).addBox(-1.75F, -6.5F, 0F, 3.5F, 13F, 8.4F)
					.texOffs(120, 178).addBox(-1.75F, -4.68F, 8.4F, 3.5F, 9.36F, 5.2F)
					.texOffs(116, 211).addBox(-1.75F, -2.86F, 13.6F, 3.5F, 5.72F, 4F)
					.texOffs(160, 199).addBox(-1.75F, -1.3F, 17.6F, 3.5F, 2.6F, 2.4F),
					PartPose.offsetAndRotation(0F, -6.5F, 9F, 1.25F, 0F, 0F));
		
				PartDefinition xp_plateK2 = plateK2.addOrReplaceChild("xp_plateK2", CubeListBuilder.create()
					.texOffs(105, 221).addBox(-1F, -5.85F, 5F, 2F, 2.4F, 18F)
					.texOffs(102, 230).addBox(-1F, 2.6F, 7F, 2F, 2.4F, 17F)
					.texOffs(127, 187).addBox(-1F, -0.65F, 14F, 2F, 2.2F, 11F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateKL2 = tail2.addOrReplaceChild("plateKL2", CubeListBuilder.create()
					.texOffs(156, 236).addBox(-1.75F, -4.55F, 0F, 3.5F, 9.1F, 5.208F)
					.texOffs(159, 179).addBox(-1.75F, -3.276F, 5.208F, 3.5F, 6.552F, 3.224F)
					.texOffs(110, 233).addBox(-1.75F, -2.002F, 8.432F, 3.5F, 4.004F, 2.48F)
					.texOffs(147, 195).addBox(-1.75F, -0.91F, 10.912F, 3.5F, 1.82F, 1.488F),
					PartPose.offsetAndRotation(-7F, -5.5F, 9F, 1.2F, -0.35F, 0F));
		
				PartDefinition xp_plateKL2 = plateKL2.addOrReplaceChild("xp_plateKL2", CubeListBuilder.create()
					.texOffs(106, 188).addBox(-1F, -4.095F, 3.1F, 2F, 2.4F, 11.16F)
					.texOffs(133, 182).addBox(-1F, 1.82F, 4.34F, 2F, 2.4F, 10.54F)
					.texOffs(130, 234).addBox(-1F, -0.455F, 8.68F, 2F, 2.2F, 6.82F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateKR2 = tail2.addOrReplaceChild("plateKR2", CubeListBuilder.create()
					.texOffs(105, 217).addBox(-1.75F, -4.55F, 0F, 3.5F, 9.1F, 5.208F)
					.texOffs(154, 200).addBox(-1.75F, -3.276F, 5.208F, 3.5F, 6.552F, 3.224F)
					.texOffs(97, 239).addBox(-1.75F, -2.002F, 8.432F, 3.5F, 4.004F, 2.48F)
					.texOffs(126, 186).addBox(-1.75F, -0.91F, 10.912F, 3.5F, 1.82F, 1.488F),
					PartPose.offsetAndRotation(7F, -5.5F, 9F, 1.2F, 0.35F, 0F));
		
				PartDefinition xp_plateKR2 = plateKR2.addOrReplaceChild("xp_plateKR2", CubeListBuilder.create()
					.texOffs(100, 229).addBox(-1F, -4.095F, 3.1F, 2F, 2.4F, 11.16F)
					.texOffs(122, 218).addBox(-1F, 1.82F, 4.34F, 2F, 2.4F, 10.54F)
					.texOffs(141, 185).addBox(-1F, -0.455F, 8.68F, 2F, 2.2F, 6.82F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateK3 = tail3.addOrReplaceChild("plateK3", CubeListBuilder.create()
					.texOffs(123, 208).addBox(-1.75F, -5.5F, 0F, 3.5F, 11F, 6.72F)
					.texOffs(139, 176).addBox(-1.75F, -3.96F, 6.72F, 3.5F, 7.92F, 4.16F)
					.texOffs(120, 234).addBox(-1.75F, -2.42F, 10.88F, 3.5F, 4.84F, 3.2F)
					.texOffs(145, 187).addBox(-1.75F, -1.1F, 14.08F, 3.5F, 2.2F, 1.92F),
					PartPose.offsetAndRotation(0F, -5F, 9F, 1.25F, 0F, 0F));
		
				PartDefinition xp_plateK3 = plateK3.addOrReplaceChild("xp_plateK3", CubeListBuilder.create()
					.texOffs(100, 198).addBox(-1F, -4.95F, 4F, 2F, 2.4F, 14.4F)
					.texOffs(111, 223).addBox(-1F, 2.2F, 5.6F, 2F, 2.4F, 13.6F)
					.texOffs(148, 187).addBox(-1F, -0.55F, 11.2F, 2F, 2.2F, 8.8F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateKL3 = tail3.addOrReplaceChild("plateKL3", CubeListBuilder.create()
					.texOffs(105, 229).addBox(-1.75F, -3.85F, 0F, 3.5F, 7.7F, 4.166F)
					.texOffs(154, 197).addBox(-1.75F, -2.772F, 4.166F, 3.5F, 5.544F, 2.579F)
					.texOffs(160, 225).addBox(-1.75F, -1.694F, 6.746F, 3.5F, 3.388F, 1.984F)
					.texOffs(154, 236).addBox(-1.75F, -0.77F, 8.73F, 3.5F, 1.54F, 1.19F),
					PartPose.offsetAndRotation(-5.5F, -4F, 9F, 1.2F, -0.35F, 0F));
		
				PartDefinition xp_plateKL3 = plateKL3.addOrReplaceChild("xp_plateKL3", CubeListBuilder.create()
					.texOffs(101, 237).addBox(-1F, -3.465F, 2.48F, 2F, 2.4F, 8.928F)
					.texOffs(154, 229).addBox(-1F, 1.54F, 3.472F, 2F, 2.4F, 8.432F)
					.texOffs(130, 207).addBox(-1F, -0.385F, 6.944F, 2F, 2.2F, 5.456F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateKR3 = tail3.addOrReplaceChild("plateKR3", CubeListBuilder.create()
					.texOffs(108, 192).addBox(-1.75F, -3.85F, 0F, 3.5F, 7.7F, 4.166F)
					.texOffs(145, 213).addBox(-1.75F, -2.772F, 4.166F, 3.5F, 5.544F, 2.579F)
					.texOffs(143, 226).addBox(-1.75F, -1.694F, 6.746F, 3.5F, 3.388F, 1.984F)
					.texOffs(133, 222).addBox(-1.75F, -0.77F, 8.73F, 3.5F, 1.54F, 1.19F),
					PartPose.offsetAndRotation(5.5F, -4F, 9F, 1.2F, 0.35F, 0F));
		
				PartDefinition xp_plateKR3 = plateKR3.addOrReplaceChild("xp_plateKR3", CubeListBuilder.create()
					.texOffs(128, 200).addBox(-1F, -3.465F, 2.48F, 2F, 2.4F, 8.928F)
					.texOffs(118, 186).addBox(-1F, 1.54F, 3.472F, 2F, 2.4F, 8.432F)
					.texOffs(129, 218).addBox(-1F, -0.385F, 6.944F, 2F, 2.2F, 5.456F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateK4 = tail4.addOrReplaceChild("plateK4", CubeListBuilder.create()
					.texOffs(149, 206).addBox(-1.75F, -4.5F, 0F, 3.5F, 9F, 5.04F)
					.texOffs(134, 214).addBox(-1.75F, -3.24F, 5.04F, 3.5F, 6.48F, 3.12F)
					.texOffs(113, 190).addBox(-1.75F, -1.98F, 8.16F, 3.5F, 3.96F, 2.4F)
					.texOffs(112, 226).addBox(-1.75F, -0.9F, 10.56F, 3.5F, 1.8F, 1.44F),
					PartPose.offsetAndRotation(0F, -4F, 9F, 1.25F, 0F, 0F));
		
				PartDefinition xp_plateK4 = plateK4.addOrReplaceChild("xp_plateK4", CubeListBuilder.create()
					.texOffs(149, 195).addBox(-1F, -4.05F, 3F, 2F, 2.4F, 10.8F)
					.texOffs(106, 228).addBox(-1F, 1.8F, 4.2F, 2F, 2.4F, 10.2F)
					.texOffs(123, 210).addBox(-1F, -0.45F, 8.4F, 2F, 2.2F, 6.6F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateK5 = tail5.addOrReplaceChild("plateK5", CubeListBuilder.create()
					.texOffs(100, 180).addBox(-1.75F, -3.5F, 0F, 3.5F, 7F, 3.78F)
					.texOffs(131, 191).addBox(-1.75F, -2.52F, 3.78F, 3.5F, 5.04F, 2.34F)
					.texOffs(109, 193).addBox(-1.75F, -1.54F, 6.12F, 3.5F, 3.08F, 1.8F)
					.texOffs(161, 194).addBox(-1.75F, -0.7F, 7.92F, 3.5F, 1.4F, 1.08F),
					PartPose.offsetAndRotation(0F, -3F, 9F, 1.25F, 0F, 0F));
		
				PartDefinition xp_plateK5 = plateK5.addOrReplaceChild("xp_plateK5", CubeListBuilder.create()
					.texOffs(127, 185).addBox(-1F, -3.15F, 2.25F, 2F, 2.4F, 8.1F)
					.texOffs(115, 238).addBox(-1F, 1.4F, 3.15F, 2F, 2.4F, 7.65F)
					.texOffs(116, 240).addBox(-1F, -0.35F, 6.3F, 2F, 2.2F, 4.95F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition plateK6 = tail6.addOrReplaceChild("plateK6", CubeListBuilder.create()
					.texOffs(148, 221).addBox(-1.75F, -2.5F, 0F, 3.5F, 5F, 2.52F)
					.texOffs(124, 176).addBox(-1.75F, -1.8F, 2.52F, 3.5F, 3.6F, 1.56F)
					.texOffs(103, 231).addBox(-1.75F, -1.1F, 4.08F, 3.5F, 2.2F, 1.2F)
					.texOffs(157, 236).addBox(-1.75F, -0.5F, 5.28F, 3.5F, 1F, 0.72F),
					PartPose.offsetAndRotation(0F, -2F, 8F, 1.25F, 0F, 0F));
		
				PartDefinition xp_plateK6 = plateK6.addOrReplaceChild("xp_plateK6", CubeListBuilder.create()
					.texOffs(117, 217).addBox(-1F, -2.25F, 1.5F, 2F, 2.4F, 5.4F)
					.texOffs(154, 198).addBox(-1F, 1F, 2.1F, 2F, 2.4F, 5.1F)
					.texOffs(102, 219).addBox(-1F, -0.25F, 4.2F, 2F, 2.2F, 3.3F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition xHeadSpike = head.addOrReplaceChild("xHeadSpike", CubeListBuilder.create()
					.texOffs(24, 230).addBox(-1F, -27F, -6F, 2F, 16F, 2F)
					.texOffs(29, 225).addBox(-0.7F, -42F, -5.7F, 1.4F, 15F, 1.4F)
					.texOffs(8, 224).addBox(-6.5F, -24F, -5F, 1.4F, 12F, 1.4F)
					.texOffs(45, 241).addBox(5.1F, -24F, -5F, 1.4F, 12F, 1.4F)
					.texOffs(18, 234).addBox(-3.5F, -20F, -9F, 1.2F, 8F, 1.2F)
					.texOffs(55, 243).addBox(2.3F, -20F, -9F, 1.2F, 8F, 1.2F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition xShoulder = torso.addOrReplaceChild("xShoulder", CubeListBuilder.create()
					.texOffs(22, 230).addBox(-22.5F, -50F, -4F, 2F, 14F, 2F)
					.texOffs(3, 235).addBox(20.5F, -50F, -4F, 2F, 14F, 2F)
					.texOffs(15, 236).addBox(-18.3F, -47F, -1F, 1.6F, 10F, 1.6F)
					.texOffs(52, 229).addBox(16.7F, -47F, -1F, 1.6F, 10F, 1.6F)
					.texOffs(32, 242).addBox(-25.8F, -46F, -6F, 1.6F, 10F, 1.6F)
					.texOffs(12, 235).addBox(24.2F, -46F, -6F, 1.6F, 10F, 1.6F)
					.texOffs(30, 240).addBox(-14.7F, -45F, -8F, 1.4F, 8F, 1.4F)
					.texOffs(9, 227).addBox(13.3F, -45F, -8F, 1.4F, 8F, 1.4F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition xThroat = neck.addOrReplaceChild("xThroat", CubeListBuilder.create()
					.texOffs(88, 30).addBox(-7.5F, -10F, -11.6F, 15F, 1.6F, 1.6F)
					.texOffs(125, 83).addBox(-7.5F, -7.5F, -11.6F, 15F, 1.6F, 1.6F)
					.texOffs(20, 136).addBox(-7.5F, -5F, -11.6F, 15F, 1.6F, 1.6F)
					.texOffs(57, 17).addBox(-7.5F, -2.5F, -11.6F, 15F, 1.6F, 1.6F)
					.texOffs(94, 70).addBox(-7.5F, 0F, -11.6F, 15F, 1.6F, 1.6F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition xBelly = torso.addOrReplaceChild("xBelly", CubeListBuilder.create()
					.texOffs(199, 211).addBox(-11F, -14F, -13.8F, 22F, 1.6F, 1.6F)
					.texOffs(204, 188).addBox(-11F, -10.8F, -13.8F, 22F, 1.6F, 1.6F)
					.texOffs(177, 241).addBox(-11F, -7.6F, -13.8F, 22F, 1.6F, 1.6F)
					.texOffs(182, 218).addBox(-11F, -4.4F, -13.8F, 22F, 1.6F, 1.6F)
					.texOffs(187, 195).addBox(-11F, -1.2F, -13.8F, 22F, 1.6F, 1.6F)
					.texOffs(176, 248).addBox(-14F, -32F, -15F, 28F, 1.8F, 1.8F)
					.texOffs(193, 225).addBox(-14F, -27.8F, -15F, 28F, 1.8F, 1.8F)
					.texOffs(190, 202).addBox(-14F, -23.6F, -15F, 28F, 1.8F, 1.8F)
					.texOffs(187, 179).addBox(-14F, -19.4F, -15F, 28F, 1.8F, 1.8F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition xThighL = thighL.addOrReplaceChild("xThighL", CubeListBuilder.create()
					.texOffs(128, 84).addBox(-10.5F, -2F, -12.8F, 21F, 2.2F, 1.8F)
					.texOffs(35, 137).addBox(-10.5F, 3F, -12.8F, 21F, 2.2F, 1.8F)
					.texOffs(72, 18).addBox(-10.5F, 8F, -12.8F, 21F, 2.2F, 1.8F)
					.texOffs(109, 71).addBox(-10.5F, 13F, -12.8F, 21F, 2.2F, 1.8F)
					.texOffs(16, 124).addBox(-10.5F, 18F, -12.8F, 21F, 2.2F, 1.8F)
					.texOffs(13, 53).addBox(-12.5F, 0F, -6F, 1.8F, 2.4F, 14F)
					.texOffs(50, 106).addBox(-12.5F, 6F, -6F, 1.8F, 2.4F, 14F)
					.texOffs(87, 0).addBox(-12.5F, 12F, -6F, 1.8F, 2.4F, 14F)
					.texOffs(124, 53).addBox(-12.5F, 18F, -6F, 1.8F, 2.4F, 14F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition xClawFootL = footL.addOrReplaceChild("xClawFootL", CubeListBuilder.create()
					.texOffs(16, 231).addBox(-8.1F, 1.5F, -28F, 3.2F, 3.2F, 7F)
					.texOffs(10, 242).addBox(-1.6F, 1.5F, -28F, 3.2F, 3.2F, 7F)
					.texOffs(4, 232).addBox(4.9F, 1.5F, -28F, 3.2F, 3.2F, 7F)
					.texOffs(28, 238).addBox(-1.5F, 1F, 11F, 3F, 3F, 6F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition xClawHandL = handL.addOrReplaceChild("xClawHandL", CubeListBuilder.create()
					.texOffs(29, 237).addBox(-4.4F, 14.5F, -4.9F, 1.8F, 8F, 1.8F)
					.texOffs(10, 224).addBox(-0.9F, 14.5F, -4.9F, 1.8F, 8F, 1.8F)
					.texOffs(47, 233).addBox(2.5F, 14.5F, -4.9F, 1.8F, 8F, 1.8F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition xThighR = thighR.addOrReplaceChild("xThighR", CubeListBuilder.create()
					.texOffs(70, 72).addBox(-10.5F, -2F, -12.8F, 21F, 2.2F, 1.8F)
					.texOffs(107, 125).addBox(-10.5F, 3F, -12.8F, 21F, 2.2F, 1.8F)
					.texOffs(14, 6).addBox(-10.5F, 8F, -12.8F, 21F, 2.2F, 1.8F)
					.texOffs(51, 59).addBox(-10.5F, 13F, -12.8F, 21F, 2.2F, 1.8F)
					.texOffs(88, 112).addBox(-10.5F, 18F, -12.8F, 21F, 2.2F, 1.8F)
					.texOffs(29, 106).addBox(-12.5F, 0F, -6F, 1.8F, 2.4F, 14F)
					.texOffs(66, 0).addBox(-12.5F, 6F, -6F, 1.8F, 2.4F, 14F)
					.texOffs(103, 53).addBox(-12.5F, 12F, -6F, 1.8F, 2.4F, 14F)
					.texOffs(140, 106).addBox(-12.5F, 18F, -6F, 1.8F, 2.4F, 14F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition xClawFootR = footR.addOrReplaceChild("xClawFootR", CubeListBuilder.create()
					.texOffs(6, 239).addBox(-8.1F, 1.5F, -28F, 3.2F, 3.2F, 7F)
					.texOffs(0, 229).addBox(-1.6F, 1.5F, -28F, 3.2F, 3.2F, 7F)
					.texOffs(37, 240).addBox(4.9F, 1.5F, -28F, 3.2F, 3.2F, 7F)
					.texOffs(22, 235).addBox(-1.5F, 1F, 11F, 3F, 3F, 6F),
					PartPose.offset(0F, 0F, 0F));
		
				PartDefinition xClawHandR = handR.addOrReplaceChild("xClawHandR", CubeListBuilder.create()
					.texOffs(5, 227).addBox(-4.4F, 14.5F, -4.9F, 1.8F, 8F, 1.8F)
					.texOffs(42, 236).addBox(-0.9F, 14.5F, -4.9F, 1.8F, 8F, 1.8F)
					.texOffs(23, 245).addBox(2.5F, 14.5F, -4.9F, 1.8F, 8F, 1.8F),
					PartPose.offset(0F, 0F, 0F));

		return LayerDefinition.create(mesh, 256, 256);
	}

	// ------------------------------------------------------------------
	// Animation
	// ------------------------------------------------------------------
	private static float smooth(float x, float a, float b) {
		float v = Mth.clamp((x - a) / (b - a), 0.0F, 1.0F);
		return v * v * (3.0F - 2.0F * v);
	}

	/** Weicher Ein- und Ausblend-Verlauf: steigt in {@code in} Ticks auf 1, fällt in den letzten {@code out} Ticks. */
	private static float env(float t, float duration, float in, float out) {
		return smooth(t, 0.0F, in) * (1.0F - smooth(t, duration - out, duration));
	}

	@Override
	public void setupAnim(GodzillaRenderState s) {
		super.setupAnim(s);
		for (Base b : bases) {
			b.reset();
		}
		final float deg = (float) Math.PI / 180F;
		for (ModelPart extra : this.reborn) {
			extra.visible = s.reborn;
		}
		float t = s.ageInTicks;
		float ph = s.stridePhase;
		float amp = s.walkAmp;
		Ability ability = Ability.byId(s.ability);
		float at = s.abilityTime;

		// ---- Kopf folgt dem Blick ----
		head.yRot += Mth.clamp(s.yRot, -60.0F, 60.0F) * deg;
		head.xRot += Mth.clamp(s.xRot, -40.0F, 40.0F) * deg;

		// ---- Atmen / Idle ----
		torso.xRot += Mth.sin(t * 0.06F) * 0.012F;
		head.yRot += Mth.sin(t * 0.02F) * 0.03F;
		jaw.xRot += 0.03F + Mth.sin(t * 0.06F) * 0.02F;

		// ---- Laufen ----
		float sw = Mth.sin(ph);
		float cw = Mth.cos(ph);
		float swing = 0.50F * amp;
		float liftL = Math.max(0.0F, cw) * amp;
		float liftR = Math.max(0.0F, -cw) * amp;
		float thL = -sw * swing - liftL * 0.35F;
		float thR = sw * swing - liftR * 0.35F;
		float shL = liftL * 0.9F;
		float shR = liftR * 0.9F;
		thighL.xRot += thL;
		thighR.xRot += thR;
		shinL.xRot += shL;
		shinR.xRot += shR;
		footL.xRot += -(thL + shL);
		footR.xRot += -(thR + shR);
		pelvis.y += Mth.cos(2.0F * ph) * 1.2F * amp;
		pelvis.zRot += sw * 0.035F * amp;
		torso.yRot += sw * 0.07F * amp;
		armL.xRot += sw * 0.35F * amp;
		armR.xRot += -sw * 0.35F * amp;
		forearmL.xRot += -0.15F * amp;
		forearmR.xRot += -0.15F * amp;
		for (int i = 0; i < 7; i++) {
			tail[i].yRot += Mth.sin(t * 0.045F - i * 0.55F) * (0.03F + 0.05F * amp);
		}

		float spin = 0.0F;

		// ---- Fähigkeiten ----
		switch (ability) {
			case ROAR -> {
				float e = env(at, ability.duration, 12.0F, 12.0F);
				torso.xRot += -0.30F * e;
				neck.xRot += -0.45F * e;
				head.xRot += -0.35F * e;
				jaw.xRot += (0.75F + 0.07F * Mth.sin(at * 1.9F)) * e;
				armL.zRot += 0.6F * e;
				armR.zRot += -0.6F * e;
				forearmL.xRot += -0.5F * e;
				forearmR.xRot += -0.5F * e;
				torso.zRot += Mth.sin(at * 2.4F) * 0.015F * e;
				tail[0].xRot += 0.25F * e;
			}
			case ATOMIC_BREATH, NUCLEAR_BREATH -> {
				float chargeT = ability == Ability.NUCLEAR_BREATH ? Ability.NUCLEAR_CHARGE_TICKS : Ability.BREATH_CHARGE_TICKS;
				float e = env(at, ability.duration, 40.0F, 12.0F);
				float fire = smooth(at, chargeT, chargeT + 4.0F) * e;
				torso.xRot += -0.18F * e;
				neck.xRot += -0.22F * e;
				jaw.xRot += (0.15F + 0.55F * smooth(at, chargeT * 0.5F, chargeT)) * e;
				armL.zRot += 0.25F * e;
				armR.zRot += -0.25F * e;
				tail[0].xRot += 0.2F * e;
				head.xRot += Mth.sin(at * 2.7F) * 0.015F * fire;
				torso.xRot += Mth.sin(at * 3.1F) * 0.01F * fire;
			}
			case CLAW -> {
				float a;
				float tw;
				if (at < 9.0F) {
					float k = smooth(at, 0.0F, 9.0F);
					a = Mth.lerp(k, 0.0F, 2.1F);
					tw = Mth.lerp(k, 0.0F, -0.45F);
				} else if (at < 15.0F) {
					float k = smooth(at, 9.0F, 15.0F);
					a = Mth.lerp(k, 2.1F, -1.4F);
					tw = Mth.lerp(k, -0.45F, 0.45F);
				} else {
					float k = smooth(at, 15.0F, 30.0F);
					a = Mth.lerp(k, -1.4F, 0.0F);
					tw = Mth.lerp(k, 0.45F, 0.0F);
				}
				armR.xRot += a;
				forearmR.xRot += a < 0.0F ? -0.2F : 0.3F;
				torso.yRot += tw;
			}
			case BITE -> {
				float rise = smooth(at, 0.0F, 10.0F) * (1.0F - smooth(at, 10.0F, 14.0F));
				float lunge = smooth(at, 10.0F, 15.0F) * (1.0F - smooth(at, 20.0F, 34.0F));
				float open = Math.max(smooth(at, 0.0F, 8.0F), lunge) * (1.0F - smooth(at, 16.0F, 19.0F)) + 0.0F;
				neck.xRot += -0.30F * rise + 0.55F * lunge;
				torso.xRot += 0.30F * lunge;
				jaw.xRot += 0.8F * open;
			}
			case STOMP -> {
				float lift = smooth(at, 0.0F, 20.0F) * (1.0F - smooth(at, 20.0F, 24.0F));
				float recover = 1.0F - smooth(at, 24.0F, 50.0F);
				float up = lift * recover;
				thighR.xRot += -0.9F * up;
				shinR.xRot += 1.0F * up;
				footR.xRot += -(0.1F * up);
				torso.xRot += -0.15F * up;
				armL.zRot += 0.3F * up;
				armR.zRot += -0.3F * up;
			}
			case TAIL_WHIP -> {
				float k = smooth(at, 4.0F, 38.0F);
				spin = k * (float) (Math.PI * 2.0);
				torso.xRot += 0.10F * env(at, ability.duration, 8.0F, 8.0F);
				for (int i = 0; i < 7; i++) {
					tail[i].yRot += 0.12F * env(at, ability.duration, 10.0F, 10.0F);
				}
			}
			default -> {
			}
		}
		// ---- Plattenwelle (Nuklear-Strahl): Platten klappen nacheinander vom Schwanz zum Kopf nach hinten und springen auf ----
		if (ability == Ability.NUCLEAR_BREATH && !this.plates.isEmpty()) {
			float front = at / (float) Ability.NUCLEAR_CHARGE_TICKS * 1.7F;
			int n = this.plates.size();
			for (int i = 0; i < n; i++) {
				float order = 1.0F - i / (float) Math.max(1, n - 1);
				float lt = front - order;
				float bump = lt > 0.0F && lt < 0.4F ? Mth.sin(lt / 0.4F * (float) Math.PI) : 0.0F;
				float open = at > Ability.NUCLEAR_CHARGE_TICKS ? 0.12F + Mth.sin(at * 0.8F + i) * 0.03F : 0.0F;
				this.plates.get(i).xRot += -0.9F * bump + open;
			}
		}
		this.root.yRot = spin;

		// ---- Auftauchen: Modell steigt aus der Tiefe ----
		this.root.y = (1.0F - s.emerge) * 118.0F;
	}
}
