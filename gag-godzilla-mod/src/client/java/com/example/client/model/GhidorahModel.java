package com.example.client.model;

import com.example.GAG;
import com.example.client.render.GhidorahRenderState;
import com.example.entity.GhidorahAbility;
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
 * King-Ghidorah-Modell (2019): drei Köpfe auf langen Hälsen mit Hörnerkrone, riesige Flügel mit
 * Fingerknochen und Membran, zwei Schwänze, kräftige Beine. Quader stammen aus dem Modell-Generator.
 */
public class GhidorahModel extends EntityModel<GhidorahRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(GAG.id("king_ghidorah"), "main");

	private final ModelPart pelvis, torso;
	private final ModelPart thighL, thighR, shinL, shinR, footL, footR;
	/** Hälse: [0]=Mitte, [1]=links, [2]=rechts; je 4 Segmente. */
	private final ModelPart[][] neck = new ModelPart[3][4];
	private final ModelPart[] head = new ModelPart[3];
	private final ModelPart[] jaw = new ModelPart[3];
	private final ModelPart[] wing = new ModelPart[2];
	private final ModelPart[] fore = new ModelPart[2];
	private final ModelPart[][] finger = new ModelPart[2][4];
	private final ModelPart[][] tail = new ModelPart[2][6];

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

	public GhidorahModel(ModelPart root) {
		super(root);
		this.pelvis = reg(root.getChild("pelvis"));
		this.torso = reg(pelvis.getChild("torso"));
		this.thighL = reg(pelvis.getChild("thighL"));
		this.thighR = reg(pelvis.getChild("thighR"));
		this.shinL = reg(thighL.getChild("shinL"));
		this.shinR = reg(thighR.getChild("shinR"));
		this.footL = reg(shinL.getChild("footL"));
		this.footR = reg(shinR.getChild("footR"));
		String[] pre = {"C", "L", "R"};
		for (int k = 0; k < 3; k++) {
			ModelPart prev = torso;
			for (int i = 0; i < 4; i++) {
				neck[k][i] = reg(prev.getChild(pre[k] + "n" + i));
				prev = neck[k][i];
			}
			head[k] = reg(prev.getChild(pre[k] + "head"));
			jaw[k] = reg(head[k].getChild(pre[k] + "jaw"));
		}
		String[] side = {"L", "R"};
		for (int w = 0; w < 2; w++) {
			wing[w] = reg(torso.getChild("wing" + side[w]));
			fore[w] = reg(wing[w].getChild("wingfore" + side[w]));
			for (int i = 0; i < 4; i++) {
				finger[w][i] = reg(fore[w].getChild("wingf" + side[w] + i));
			}
		}
		String[] tn = {"tailA", "tailB"};
		for (int k = 0; k < 2; k++) {
			ModelPart prev = pelvis;
			for (int i = 0; i < 6; i++) {
				tail[k][i] = reg(prev.getChild(tn[k] + i));
				prev = tail[k][i];
			}
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition pelvis = root.addOrReplaceChild("pelvis", CubeListBuilder.create()
					.texOffs(37, 53).addBox(-11F, -9F, -9F, 22F, 18F, 18F)
					.texOffs(74, 106).addBox(-9F, -5F, 7F, 18F, 12F, 6F),
					PartPose.offset(0F, -26.393F, 0F));
		
				PartDefinition torso = pelvis.addOrReplaceChild("torso", CubeListBuilder.create()
					.texOffs(23, 19).addBox(-12F, -14F, -10F, 24F, 16F, 20F)
					.texOffs(72, 80).addBox(-14F, -36F, -11F, 28F, 22F, 22F)
					.texOffs(181, 177).addBox(-8F, -34F, -12.2F, 16F, 34F, 1.2F)
					.texOffs(82, 8).addBox(-17F, -37F, -6F, 6F, 9F, 12F)
					.texOffs(119, 61).addBox(11F, -37F, -6F, 6F, 9F, 12F)
					.texOffs(26, 240).addBox(-1F, -36F, 10.5F, 2F, 5F, 3F)
					.texOffs(9, 245).addBox(-1F, -28F, 10.5F, 2F, 5F, 3F)
					.texOffs(46, 226).addBox(-1F, -20F, 10.5F, 2F, 5F, 3F)
					.texOffs(29, 231).addBox(-1F, -12F, 10.5F, 2F, 5F, 3F),
					PartPose.offsetAndRotation(0F, -8F, -1F, 0.3F, 0F, 0F));
		
				PartDefinition thighL = pelvis.addOrReplaceChild("thighL", CubeListBuilder.create()
					.texOffs(72, 76).addBox(-6.5F, -3F, -6.5F, 13F, 23F, 13F),
					PartPose.offsetAndRotation(-10F, 6F, 0F, -0.35F, 0F, 0F));
		
				PartDefinition shinL = thighL.addOrReplaceChild("shinL", CubeListBuilder.create()
					.texOffs(73, 117).addBox(-5F, 0F, -5F, 10F, 23F, 10F),
					PartPose.offsetAndRotation(0F, 21F, 0F, 0.7F, 0F, 0F));
		
				PartDefinition footL = shinL.addOrReplaceChild("footL", CubeListBuilder.create()
					.texOffs(22, 110).addBox(-6F, 0F, -8F, 12F, 4F, 14F)
					.texOffs(81, 127).addBox(-5.8F, 0.5F, -13F, 3.6F, 3.5F, 5F)
					.texOffs(9, 240).addBox(-5F, 1.5F, -16.5F, 2F, 2F, 3.5F)
					.texOffs(155, 66).addBox(-1.8F, 0.5F, -13F, 3.6F, 3.5F, 5F)
					.texOffs(30, 242).addBox(-1F, 1.5F, -16.5F, 2F, 2F, 3.5F)
					.texOffs(71, 5).addBox(2.2F, 0.5F, -13F, 3.6F, 3.5F, 5F)
					.texOffs(51, 244).addBox(3F, 1.5F, -16.5F, 2F, 2F, 3.5F),
					PartPose.offsetAndRotation(0F, 22F, 0F, -0.35F, 0F, 0F));
		
				PartDefinition thighR = pelvis.addOrReplaceChild("thighR", CubeListBuilder.create()
					.texOffs(33, 133).addBox(-6.5F, -3F, -6.5F, 13F, 23F, 13F),
					PartPose.offsetAndRotation(10F, 6F, 0F, -0.35F, 0F, 0F));
		
				PartDefinition shinR = thighR.addOrReplaceChild("shinR", CubeListBuilder.create()
					.texOffs(134, 22).addBox(-5F, 0F, -5F, 10F, 23F, 10F),
					PartPose.offsetAndRotation(0F, 21F, 0F, 0.7F, 0F, 0F));
		
				PartDefinition footR = shinR.addOrReplaceChild("footR", CubeListBuilder.create()
					.texOffs(107, 113).addBox(-6F, 0F, -8F, 12F, 4F, 14F)
					.texOffs(98, 103).addBox(-5.8F, 0.5F, -13F, 3.6F, 3.5F, 5F)
					.texOffs(24, 249).addBox(-5F, 1.5F, -16.5F, 2F, 2F, 3.5F)
					.texOffs(14, 42).addBox(-1.8F, 0.5F, -13F, 3.6F, 3.5F, 5F)
					.texOffs(45, 225).addBox(-1F, 1.5F, -16.5F, 2F, 2F, 3.5F)
					.texOffs(88, 148).addBox(2.2F, 0.5F, -13F, 3.6F, 3.5F, 5F)
					.texOffs(13, 227).addBox(3F, 1.5F, -16.5F, 2F, 2F, 3.5F),
					PartPose.offsetAndRotation(0F, 22F, 0F, -0.35F, 0F, 0F));
		
				PartDefinition Cn0 = torso.addOrReplaceChild("Cn0", CubeListBuilder.create()
					.texOffs(22, 90).addBox(-5F, -14F, -5F, 10F, 16F, 10F),
					PartPose.offsetAndRotation(0F, -33F, -4F, -0.45F, 0F, 0F));
		
				PartDefinition Cn1 = Cn0.addOrReplaceChild("Cn1", CubeListBuilder.create()
					.texOffs(27, 133).addBox(-4.5F, -14F, -4.5F, 9F, 16F, 9F),
					PartPose.offsetAndRotation(0F, -14F, 0F, 0.3F, 0F, 0F));
		
				PartDefinition Cn2 = Cn1.addOrReplaceChild("Cn2", CubeListBuilder.create()
					.texOffs(32, 24).addBox(-4F, -14F, -4F, 8F, 16F, 8F),
					PartPose.offsetAndRotation(0F, -14F, 0F, 0.3F, 0F, 0F));
		
				PartDefinition Cn3 = Cn2.addOrReplaceChild("Cn3", CubeListBuilder.create()
					.texOffs(37, 66).addBox(-3.5F, -14F, -3.5F, 7F, 16F, 7F),
					PartPose.offsetAndRotation(0F, -14F, 0F, 0.3F, 0F, 0F));
		
				PartDefinition Chead = Cn3.addOrReplaceChild("Chead", CubeListBuilder.create()
					.texOffs(106, 97).addBox(-6F, -8F, -9F, 12F, 9F, 12F)
					.texOffs(107, 128).addBox(-4.5F, -6F, -22F, 9F, 6F, 13F)
					.texOffs(0, 93).addBox(-2.5F, -8F, -20F, 5F, 2F, 9F)
					.texOffs(76, 241).addBox(-6.4F, -6F, -8F, 1.2F, 2.2F, 3F)
					.texOffs(67, 244).addBox(5.2F, -6F, -8F, 1.2F, 2.2F, 3F)
					.texOffs(15, 199).addBox(-4F, 0.8F, -21F, 8F, 0.8F, 19F)
					.texOffs(94, 1).addBox(-7F, -4F, -3F, 3F, 5F, 8F)
					.texOffs(131, 54).addBox(4F, -4F, -3F, 3F, 5F, 8F)
					.texOffs(54, 238).addBox(-4.4F, 1F, -21F, 1F, 2.6F, 1F)
					.texOffs(31, 235).addBox(3.4F, 1F, -21F, 1F, 2.6F, 1F)
					.texOffs(8, 232).addBox(-4.4F, 1F, -18.6F, 1F, 2.6F, 1F)
					.texOffs(45, 229).addBox(3.4F, 1F, -18.6F, 1F, 2.6F, 1F)
					.texOffs(22, 226).addBox(-4.4F, 1F, -16.2F, 1F, 2.6F, 1F)
					.texOffs(59, 251).addBox(3.4F, 1F, -16.2F, 1F, 2.6F, 1F)
					.texOffs(36, 248).addBox(-4.4F, 1F, -13.8F, 1F, 2.6F, 1F)
					.texOffs(13, 245).addBox(3.4F, 1F, -13.8F, 1F, 2.6F, 1F)
					.texOffs(50, 242).addBox(-4.4F, 1F, -11.4F, 1F, 2.6F, 1F)
					.texOffs(27, 239).addBox(3.4F, 1F, -11.4F, 1F, 2.6F, 1F)
					.texOffs(4, 236).addBox(-4.4F, 1F, -9F, 1F, 2.6F, 1F)
					.texOffs(41, 233).addBox(3.4F, 1F, -9F, 1F, 2.6F, 1F),
					PartPose.offsetAndRotation(0F, -13F, 0F, 0.3F, 0F, 0F));
		
				PartDefinition Cjaw = Chead.addOrReplaceChild("Cjaw", CubeListBuilder.create()
					.texOffs(46, 108).addBox(-4F, 0F, -20F, 8F, 3.5F, 19F)
					.texOffs(14, 181).addBox(-3.6F, -0.8F, -19F, 7.2F, 0.8F, 17F)
					.texOffs(32, 224).addBox(-3.7F, -2.2F, -19F, 1F, 2.2F, 1F)
					.texOffs(9, 249).addBox(2.7F, -2.2F, -19F, 1F, 2.2F, 1F)
					.texOffs(46, 246).addBox(-3.7F, -2.2F, -16.4F, 1F, 2.2F, 1F)
					.texOffs(23, 243).addBox(2.7F, -2.2F, -16.4F, 1F, 2.2F, 1F)
					.texOffs(0, 240).addBox(-3.7F, -2.2F, -13.8F, 1F, 2.2F, 1F)
					.texOffs(37, 237).addBox(2.7F, -2.2F, -13.8F, 1F, 2.2F, 1F)
					.texOffs(14, 234).addBox(-3.7F, -2.2F, -11.2F, 1F, 2.2F, 1F)
					.texOffs(51, 231).addBox(2.7F, -2.2F, -11.2F, 1F, 2.2F, 1F)
					.texOffs(28, 228).addBox(-3.7F, -2.2F, -8.6F, 1F, 2.2F, 1F)
					.texOffs(5, 225).addBox(2.7F, -2.2F, -8.6F, 1F, 2.2F, 1F),
					PartPose.offset(0F, 0F, -1F));
		
				PartDefinition Chorn0L = Chead.addOrReplaceChild("Chorn0L", CubeListBuilder.create()
					.texOffs(12, 227).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 14F),
					PartPose.offsetAndRotation(-4F, -8F, 0F, 0.45F, -0.15F, 0F));
		
				PartDefinition Chorn0R = Chead.addOrReplaceChild("Chorn0R", CubeListBuilder.create()
					.texOffs(19, 235).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 14F),
					PartPose.offsetAndRotation(4F, -8F, 0F, 0.45F, 0.15F, 0F));
		
				PartDefinition Chorn1L = Chead.addOrReplaceChild("Chorn1L", CubeListBuilder.create()
					.texOffs(0, 224).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 12F),
					PartPose.offsetAndRotation(-5.5F, -6F, 0F, 0.45F, -0.55F, 0F));
		
				PartDefinition Chorn1R = Chead.addOrReplaceChild("Chorn1R", CubeListBuilder.create()
					.texOffs(3, 226).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 12F),
					PartPose.offsetAndRotation(5.5F, -6F, 0F, 0.45F, 0.55F, 0F));
		
				PartDefinition Chorn2L = Chead.addOrReplaceChild("Chorn2L", CubeListBuilder.create()
					.texOffs(30, 234).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 9F),
					PartPose.offsetAndRotation(-6F, -3F, 0F, 0.45F, -0.9F, 0F));
		
				PartDefinition Chorn2R = Chead.addOrReplaceChild("Chorn2R", CubeListBuilder.create()
					.texOffs(27, 227).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 9F),
					PartPose.offsetAndRotation(6F, -3F, 0F, 0.45F, 0.9F, 0F));
		
				PartDefinition Chorn3 = Chead.addOrReplaceChild("Chorn3", CubeListBuilder.create()
					.texOffs(12, 240).addBox(-1.2F, -1.2F, 0F, 2.4F, 2.4F, 10F),
					PartPose.offsetAndRotation(0F, -8F, -6F, 0.35F, 0F, 0F));
		
				PartDefinition Ln0 = torso.addOrReplaceChild("Ln0", CubeListBuilder.create()
					.texOffs(41, 69).addBox(-4.5F, -13F, -4.5F, 9F, 15F, 9F),
					PartPose.offsetAndRotation(-9F, -33F, -5F, -0.3F, 0F, -0.55F));
		
				PartDefinition Ln1 = Ln0.addOrReplaceChild("Ln1", CubeListBuilder.create()
					.texOffs(2, 97).addBox(-4F, -13F, -4F, 8F, 15F, 8F),
					PartPose.offsetAndRotation(0F, -13F, 0F, 0.28F, 0F, 0F));
		
				PartDefinition Ln2 = Ln1.addOrReplaceChild("Ln2", CubeListBuilder.create()
					.texOffs(111, 125).addBox(-3.5F, -13F, -3.5F, 7F, 15F, 7F),
					PartPose.offsetAndRotation(0F, -13F, 0F, 0.28F, 0F, 0F));
		
				PartDefinition Ln3 = Ln2.addOrReplaceChild("Ln3", CubeListBuilder.create()
					.texOffs(76, 153).addBox(-3F, -13F, -3F, 6F, 15F, 6F),
					PartPose.offsetAndRotation(0F, -13F, 0F, 0.28F, 0F, 0F));
		
				PartDefinition Lhead = Ln3.addOrReplaceChild("Lhead", CubeListBuilder.create()
					.texOffs(33, 51).addBox(-6F, -8F, -9F, 12F, 9F, 12F)
					.texOffs(114, 52).addBox(-4.5F, -6F, -22F, 9F, 6F, 13F)
					.texOffs(111, 62).addBox(-2.5F, -8F, -20F, 5F, 2F, 9F)
					.texOffs(80, 240).addBox(-6.4F, -6F, -8F, 1.2F, 2.2F, 3F)
					.texOffs(71, 243).addBox(5.2F, -6F, -8F, 1.2F, 2.2F, 3F)
					.texOffs(10, 182).addBox(-4F, 0.8F, -21F, 8F, 0.8F, 19F)
					.texOffs(145, 161).addBox(-7F, -4F, -3F, 3F, 5F, 8F)
					.texOffs(28, 51).addBox(4F, -4F, -3F, 3F, 5F, 8F)
					.texOffs(25, 249).addBox(-4.4F, 1F, -21F, 1F, 2.6F, 1F)
					.texOffs(2, 246).addBox(3.4F, 1F, -21F, 1F, 2.6F, 1F)
					.texOffs(39, 243).addBox(-4.4F, 1F, -18.6F, 1F, 2.6F, 1F)
					.texOffs(16, 240).addBox(3.4F, 1F, -18.6F, 1F, 2.6F, 1F)
					.texOffs(53, 237).addBox(-4.4F, 1F, -16.2F, 1F, 2.6F, 1F)
					.texOffs(30, 234).addBox(3.4F, 1F, -16.2F, 1F, 2.6F, 1F)
					.texOffs(7, 231).addBox(-4.4F, 1F, -13.8F, 1F, 2.6F, 1F)
					.texOffs(44, 228).addBox(3.4F, 1F, -13.8F, 1F, 2.6F, 1F)
					.texOffs(21, 225).addBox(-4.4F, 1F, -11.4F, 1F, 2.6F, 1F)
					.texOffs(58, 250).addBox(3.4F, 1F, -11.4F, 1F, 2.6F, 1F)
					.texOffs(35, 247).addBox(-4.4F, 1F, -9F, 1F, 2.6F, 1F)
					.texOffs(12, 244).addBox(3.4F, 1F, -9F, 1F, 2.6F, 1F),
					PartPose.offsetAndRotation(0F, -12F, 0F, 0.3F, -0.35F, 0F));
		
				PartDefinition Ljaw = Lhead.addOrReplaceChild("Ljaw", CubeListBuilder.create()
					.texOffs(51, 92).addBox(-4F, 0F, -20F, 8F, 3.5F, 19F)
					.texOffs(7, 180).addBox(-3.6F, -0.8F, -19F, 7.2F, 0.8F, 17F)
					.texOffs(3, 235).addBox(-3.7F, -2.2F, -19F, 1F, 2.2F, 1F)
					.texOffs(40, 232).addBox(2.7F, -2.2F, -19F, 1F, 2.2F, 1F)
					.texOffs(17, 229).addBox(-3.7F, -2.2F, -16.4F, 1F, 2.2F, 1F)
					.texOffs(54, 226).addBox(2.7F, -2.2F, -16.4F, 1F, 2.2F, 1F)
					.texOffs(31, 251).addBox(-3.7F, -2.2F, -13.8F, 1F, 2.2F, 1F)
					.texOffs(8, 248).addBox(2.7F, -2.2F, -13.8F, 1F, 2.2F, 1F)
					.texOffs(45, 245).addBox(-3.7F, -2.2F, -11.2F, 1F, 2.2F, 1F)
					.texOffs(22, 242).addBox(2.7F, -2.2F, -11.2F, 1F, 2.2F, 1F)
					.texOffs(59, 239).addBox(-3.7F, -2.2F, -8.6F, 1F, 2.2F, 1F)
					.texOffs(36, 236).addBox(2.7F, -2.2F, -8.6F, 1F, 2.2F, 1F),
					PartPose.offset(0F, 0F, -1F));
		
				PartDefinition Lhorn0L = Lhead.addOrReplaceChild("Lhorn0L", CubeListBuilder.create()
					.texOffs(13, 226).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 14F),
					PartPose.offsetAndRotation(-4F, -8F, 0F, 0.45F, -0.15F, 0F));
		
				PartDefinition Lhorn0R = Lhead.addOrReplaceChild("Lhorn0R", CubeListBuilder.create()
					.texOffs(20, 234).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 14F),
					PartPose.offsetAndRotation(4F, -8F, 0F, 0.45F, 0.15F, 0F));
		
				PartDefinition Lhorn1L = Lhead.addOrReplaceChild("Lhorn1L", CubeListBuilder.create()
					.texOffs(27, 225).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 12F),
					PartPose.offsetAndRotation(-5.5F, -6F, 0F, 0.45F, -0.55F, 0F));
		
				PartDefinition Lhorn1R = Lhead.addOrReplaceChild("Lhorn1R", CubeListBuilder.create()
					.texOffs(30, 227).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 12F),
					PartPose.offsetAndRotation(5.5F, -6F, 0F, 0.45F, 0.55F, 0F));
		
				PartDefinition Lhorn2L = Lhead.addOrReplaceChild("Lhorn2L", CubeListBuilder.create()
					.texOffs(21, 233).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 9F),
					PartPose.offsetAndRotation(-6F, -3F, 0F, 0.45F, -0.9F, 0F));
		
				PartDefinition Lhorn2R = Lhead.addOrReplaceChild("Lhorn2R", CubeListBuilder.create()
					.texOffs(18, 226).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 9F),
					PartPose.offsetAndRotation(6F, -3F, 0F, 0.45F, 0.9F, 0F));
		
				PartDefinition Lhorn3 = Lhead.addOrReplaceChild("Lhorn3", CubeListBuilder.create()
					.texOffs(4, 239).addBox(-1.2F, -1.2F, 0F, 2.4F, 2.4F, 10F),
					PartPose.offsetAndRotation(0F, -8F, -6F, 0.35F, 0F, 0F));
		
				PartDefinition Rn0 = torso.addOrReplaceChild("Rn0", CubeListBuilder.create()
					.texOffs(92, 68).addBox(-4.5F, -13F, -4.5F, 9F, 15F, 9F),
					PartPose.offsetAndRotation(9F, -33F, -5F, -0.3F, 0F, 0.55F));
		
				PartDefinition Rn1 = Rn0.addOrReplaceChild("Rn1", CubeListBuilder.create()
					.texOffs(9, 81).addBox(-4F, -13F, -4F, 8F, 15F, 8F),
					PartPose.offsetAndRotation(0F, -13F, 0F, 0.28F, 0F, 0F));
		
				PartDefinition Rn2 = Rn1.addOrReplaceChild("Rn2", CubeListBuilder.create()
					.texOffs(74, 94).addBox(-3.5F, -13F, -3.5F, 7F, 15F, 7F),
					PartPose.offsetAndRotation(0F, -13F, 0F, 0.28F, 0F, 0F));
		
				PartDefinition Rn3 = Rn2.addOrReplaceChild("Rn3", CubeListBuilder.create()
					.texOffs(147, 107).addBox(-3F, -13F, -3F, 6F, 15F, 6F),
					PartPose.offsetAndRotation(0F, -13F, 0F, 0.28F, 0F, 0F));
		
				PartDefinition Rhead = Rn3.addOrReplaceChild("Rhead", CubeListBuilder.create()
					.texOffs(88, 5).addBox(-6F, -8F, -9F, 12F, 9F, 12F)
					.texOffs(121, 133).addBox(-4.5F, -6F, -22F, 9F, 6F, 13F)
					.texOffs(74, 31).addBox(-2.5F, -8F, -20F, 5F, 2F, 9F)
					.texOffs(84, 249).addBox(-6.4F, -6F, -8F, 1.2F, 2.2F, 3F)
					.texOffs(75, 242).addBox(5.2F, -6F, -8F, 1.2F, 2.2F, 3F)
					.texOffs(5, 193).addBox(-4F, 0.8F, -21F, 8F, 0.8F, 19F)
					.texOffs(42, 158).addBox(-7F, -4F, -3F, 3F, 5F, 8F)
					.texOffs(79, 48).addBox(4F, -4F, -3F, 3F, 5F, 8F)
					.texOffs(56, 232).addBox(-4.4F, 1F, -21F, 1F, 2.6F, 1F)
					.texOffs(33, 229).addBox(3.4F, 1F, -21F, 1F, 2.6F, 1F)
					.texOffs(10, 226).addBox(-4.4F, 1F, -18.6F, 1F, 2.6F, 1F)
					.texOffs(47, 251).addBox(3.4F, 1F, -18.6F, 1F, 2.6F, 1F)
					.texOffs(24, 248).addBox(-4.4F, 1F, -16.2F, 1F, 2.6F, 1F)
					.texOffs(1, 245).addBox(3.4F, 1F, -16.2F, 1F, 2.6F, 1F)
					.texOffs(38, 242).addBox(-4.4F, 1F, -13.8F, 1F, 2.6F, 1F)
					.texOffs(15, 239).addBox(3.4F, 1F, -13.8F, 1F, 2.6F, 1F)
					.texOffs(52, 236).addBox(-4.4F, 1F, -11.4F, 1F, 2.6F, 1F)
					.texOffs(29, 233).addBox(3.4F, 1F, -11.4F, 1F, 2.6F, 1F)
					.texOffs(6, 230).addBox(-4.4F, 1F, -9F, 1F, 2.6F, 1F)
					.texOffs(43, 227).addBox(3.4F, 1F, -9F, 1F, 2.6F, 1F),
					PartPose.offsetAndRotation(0F, -12F, 0F, 0.3F, 0.35F, 0F));
		
				PartDefinition Rjaw = Rhead.addOrReplaceChild("Rjaw", CubeListBuilder.create()
					.texOffs(56, 76).addBox(-4F, 0F, -20F, 8F, 3.5F, 19F)
					.texOffs(0, 179).addBox(-3.6F, -0.8F, -19F, 7.2F, 0.8F, 17F)
					.texOffs(34, 246).addBox(-3.7F, -2.2F, -19F, 1F, 2.2F, 1F)
					.texOffs(11, 243).addBox(2.7F, -2.2F, -19F, 1F, 2.2F, 1F)
					.texOffs(48, 240).addBox(-3.7F, -2.2F, -16.4F, 1F, 2.2F, 1F)
					.texOffs(25, 237).addBox(2.7F, -2.2F, -16.4F, 1F, 2.2F, 1F)
					.texOffs(2, 234).addBox(-3.7F, -2.2F, -13.8F, 1F, 2.2F, 1F)
					.texOffs(39, 231).addBox(2.7F, -2.2F, -13.8F, 1F, 2.2F, 1F)
					.texOffs(16, 228).addBox(-3.7F, -2.2F, -11.2F, 1F, 2.2F, 1F)
					.texOffs(53, 225).addBox(2.7F, -2.2F, -11.2F, 1F, 2.2F, 1F)
					.texOffs(30, 250).addBox(-3.7F, -2.2F, -8.6F, 1F, 2.2F, 1F)
					.texOffs(7, 247).addBox(2.7F, -2.2F, -8.6F, 1F, 2.2F, 1F),
					PartPose.offset(0F, 0F, -1F));
		
				PartDefinition Rhorn0L = Rhead.addOrReplaceChild("Rhorn0L", CubeListBuilder.create()
					.texOffs(14, 225).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 14F),
					PartPose.offsetAndRotation(-4F, -8F, 0F, 0.45F, -0.15F, 0F));
		
				PartDefinition Rhorn0R = Rhead.addOrReplaceChild("Rhorn0R", CubeListBuilder.create()
					.texOffs(21, 233).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 14F),
					PartPose.offsetAndRotation(4F, -8F, 0F, 0.45F, 0.15F, 0F));
		
				PartDefinition Rhorn1L = Rhead.addOrReplaceChild("Rhorn1L", CubeListBuilder.create()
					.texOffs(20, 226).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 12F),
					PartPose.offsetAndRotation(-5.5F, -6F, 0F, 0.45F, -0.55F, 0F));
		
				PartDefinition Rhorn1R = Rhead.addOrReplaceChild("Rhorn1R", CubeListBuilder.create()
					.texOffs(23, 228).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 12F),
					PartPose.offsetAndRotation(5.5F, -6F, 0F, 0.45F, 0.55F, 0F));
		
				PartDefinition Rhorn2L = Rhead.addOrReplaceChild("Rhorn2L", CubeListBuilder.create()
					.texOffs(12, 232).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 9F),
					PartPose.offsetAndRotation(-6F, -3F, 0F, 0.45F, -0.9F, 0F));
		
				PartDefinition Rhorn2R = Rhead.addOrReplaceChild("Rhorn2R", CubeListBuilder.create()
					.texOffs(9, 225).addBox(-1.4F, -1.4F, 0F, 2.8F, 2.8F, 9F),
					PartPose.offsetAndRotation(6F, -3F, 0F, 0.45F, 0.9F, 0F));
		
				PartDefinition Rhorn3 = Rhead.addOrReplaceChild("Rhorn3", CubeListBuilder.create()
					.texOffs(35, 238).addBox(-1.2F, -1.2F, 0F, 2.4F, 2.4F, 10F),
					PartPose.offsetAndRotation(0F, -8F, -6F, 0.35F, 0F, 0F));
		
				PartDefinition wingL = torso.addOrReplaceChild("wingL", CubeListBuilder.create()
					.texOffs(51, 107).addBox(-26F, -4F, -4F, 26F, 8F, 8F)
					.texOffs(72, 120).addBox(-8F, -6F, -6F, 8F, 12F, 12F),
					PartPose.offsetAndRotation(-15F, -31F, 8F, 0F, -0.35F, 0.55F));
		
				PartDefinition wingforeL = wingL.addOrReplaceChild("wingforeL", CubeListBuilder.create()
					.texOffs(69, 5).addBox(-36F, -3F, -3F, 36F, 6F, 6F),
					PartPose.offsetAndRotation(-26F, 0F, 0F, 0F, 0.85F, -0.3F));
		
				PartDefinition wingfL0 = wingforeL.addOrReplaceChild("wingfL0", CubeListBuilder.create()
					.texOffs(2, 86).addBox(-78F, -1.5F, -1.5F, 78F, 3F, 3F)
					.texOffs(287, 13).addBox(-75F, -0.5F, 1.5F, 75F, 1F, 28F),
					PartPose.offsetAndRotation(-36F, 0F, 0F, 0F, -0.15F, 0F));
		
				PartDefinition wingfL1 = wingforeL.addOrReplaceChild("wingfL1", CubeListBuilder.create()
					.texOffs(0, 22).addBox(-84F, -1.5F, -1.5F, 84F, 3F, 3F)
					.texOffs(281, 119).addBox(-81F, -0.5F, 1.5F, 81F, 1F, 28F),
					PartPose.offsetAndRotation(-36F, 0F, 0F, 0F, 0.3F, 0F));
		
				PartDefinition wingfL2 = wingforeL.addOrReplaceChild("wingfL2", CubeListBuilder.create()
					.texOffs(4, 128).addBox(-74F, -1.5F, -1.5F, 74F, 3F, 3F)
					.texOffs(287, 225).addBox(-71F, -0.5F, 1.5F, 71F, 1F, 28F),
					PartPose.offsetAndRotation(-36F, 0F, 0F, 0F, 0.78F, 0F));
		
				PartDefinition wingfL3 = wingforeL.addOrReplaceChild("wingfL3", CubeListBuilder.create()
					.texOffs(6, 64).addBox(-58F, -1.5F, -1.5F, 58F, 3F, 3F)
					.texOffs(299, 104).addBox(-55F, -0.5F, 1.5F, 55F, 1F, 28F),
					PartPose.offsetAndRotation(-36F, 0F, 0F, 0F, 1.25F, 0F));
		
				PartDefinition wingR = torso.addOrReplaceChild("wingR", CubeListBuilder.create()
					.texOffs(26, 50).addBox(0F, -4F, -4F, 26F, 8F, 8F)
					.texOffs(71, 95).addBox(0F, -6F, -6F, 8F, 12F, 12F),
					PartPose.offsetAndRotation(15F, -31F, 8F, 0F, 0.35F, -0.55F));
		
				PartDefinition wingforeR = wingR.addOrReplaceChild("wingforeR", CubeListBuilder.create()
					.texOffs(16, 96).addBox(0F, -3F, -3F, 36F, 6F, 6F),
					PartPose.offsetAndRotation(26F, 0F, 0F, 0F, -0.85F, 0.3F));
		
				PartDefinition wingfR0 = wingforeR.addOrReplaceChild("wingfR0", CubeListBuilder.create()
					.texOffs(3, 159).addBox(0F, -1.5F, -1.5F, 78F, 3F, 3F)
					.texOffs(294, 142).addBox(0F, -0.5F, 1.5F, 75F, 1F, 28F),
					PartPose.offsetAndRotation(36F, 0F, 0F, 0F, 0.15F, 0F));
		
				PartDefinition wingfR1 = wingforeR.addOrReplaceChild("wingfR1", CubeListBuilder.create()
					.texOffs(1, 95).addBox(0F, -1.5F, -1.5F, 84F, 3F, 3F)
					.texOffs(270, 21).addBox(0F, -0.5F, 1.5F, 81F, 1F, 28F),
					PartPose.offsetAndRotation(36F, 0F, 0F, 0F, -0.3F, 0F));
		
				PartDefinition wingfR2 = wingforeR.addOrReplaceChild("wingfR2", CubeListBuilder.create()
					.texOffs(15, 31).addBox(0F, -1.5F, -1.5F, 74F, 3F, 3F)
					.texOffs(288, 127).addBox(0F, -0.5F, 1.5F, 71F, 1F, 28F),
					PartPose.offsetAndRotation(36F, 0F, 0F, 0F, -0.78F, 0F));
		
				PartDefinition wingfR3 = wingforeR.addOrReplaceChild("wingfR3", CubeListBuilder.create()
					.texOffs(35, 137).addBox(0F, -1.5F, -1.5F, 58F, 3F, 3F)
					.texOffs(256, 6).addBox(0F, -0.5F, 1.5F, 55F, 1F, 28F),
					PartPose.offsetAndRotation(36F, 0F, 0F, 0F, -1.25F, 0F));
		
				PartDefinition tailA0 = pelvis.addOrReplaceChild("tailA0", CubeListBuilder.create()
					.texOffs(1, 17).addBox(-5F, -4F, 0F, 10F, 8F, 16F)
					.texOffs(38, 245).addBox(-1F, -7F, 2F, 2F, 4F, 3F),
					PartPose.offsetAndRotation(-4F, 0F, 11F, 0.05F, -0.32F, 0F));
		
				PartDefinition tailA1 = tailA0.addOrReplaceChild("tailA1", CubeListBuilder.create()
					.texOffs(93, 60).addBox(-4.5F, -3.5F, 0F, 9F, 7F, 16F),
					PartPose.offsetAndRotation(0F, 0F, 16F, 0F, -0.06F, 0F));
		
				PartDefinition tailA2 = tailA1.addOrReplaceChild("tailA2", CubeListBuilder.create()
					.texOffs(24, 50).addBox(-4F, -3F, 0F, 8F, 6F, 16F)
					.texOffs(41, 229).addBox(-1F, -6F, 2F, 2F, 4F, 3F),
					PartPose.offsetAndRotation(0F, 0F, 16F, -0.05F, -0.06F, 0F));
		
				PartDefinition tailA3 = tailA2.addOrReplaceChild("tailA3", CubeListBuilder.create()
					.texOffs(122, 93).addBox(-3.5F, -2.5F, 0F, 7F, 5F, 16F),
					PartPose.offsetAndRotation(0F, 0F, 16F, -0.08F, -0.06F, 0F));
		
				PartDefinition tailA4 = tailA3.addOrReplaceChild("tailA4", CubeListBuilder.create()
					.texOffs(55, 83).addBox(-3F, -2F, 0F, 6F, 4F, 16F)
					.texOffs(44, 238).addBox(-1F, -5F, 2F, 2F, 4F, 3F),
					PartPose.offsetAndRotation(0F, 0F, 16F, -0.08F, -0.06F, 0F));
		
				PartDefinition tailA5 = tailA4.addOrReplaceChild("tailA5", CubeListBuilder.create()
					.texOffs(133, 0).addBox(-2F, -1.5F, 0F, 4F, 3F, 14F),
					PartPose.offsetAndRotation(0F, 0F, 16F, -0.05F, -0.06F, 0F));
		
				PartDefinition tailB0 = pelvis.addOrReplaceChild("tailB0", CubeListBuilder.create()
					.texOffs(86, 38).addBox(-5F, -4F, 0F, 10F, 8F, 16F)
					.texOffs(47, 247).addBox(-1F, -7F, 2F, 2F, 4F, 3F),
					PartPose.offsetAndRotation(4F, 0F, 11F, 0.05F, 0.32F, 0F));
		
				PartDefinition tailB1 = tailB0.addOrReplaceChild("tailB1", CubeListBuilder.create()
					.texOffs(48, 78).addBox(-4.5F, -3.5F, 0F, 9F, 7F, 16F),
					PartPose.offsetAndRotation(0F, 0F, 16F, 0F, 0.06F, 0F));
		
				PartDefinition tailB2 = tailB1.addOrReplaceChild("tailB2", CubeListBuilder.create()
					.texOffs(101, 65).addBox(-4F, -3F, 0F, 8F, 6F, 16F)
					.texOffs(50, 231).addBox(-1F, -6F, 2F, 2F, 4F, 3F),
					PartPose.offsetAndRotation(0F, 0F, 16F, -0.05F, 0.06F, 0F));
		
				PartDefinition tailB3 = tailB2.addOrReplaceChild("tailB3", CubeListBuilder.create()
					.texOffs(65, 105).addBox(-3.5F, -2.5F, 0F, 7F, 5F, 16F),
					PartPose.offsetAndRotation(0F, 0F, 16F, -0.08F, 0.06F, 0F));
		
				PartDefinition tailB4 = tailB3.addOrReplaceChild("tailB4", CubeListBuilder.create()
					.texOffs(124, 92).addBox(-3F, -2F, 0F, 6F, 4F, 16F)
					.texOffs(53, 240).addBox(-1F, -5F, 2F, 2F, 4F, 3F),
					PartPose.offsetAndRotation(0F, 0F, 16F, -0.08F, 0.06F, 0F));
		
				PartDefinition tailB5 = tailB4.addOrReplaceChild("tailB5", CubeListBuilder.create()
					.texOffs(46, 0).addBox(-2F, -1.5F, 0F, 4F, 3F, 14F),
					PartPose.offsetAndRotation(0F, 0F, 16F, -0.05F, 0.06F, 0F));
		
				PartDefinition tailAtip = tailA5.addOrReplaceChild("tailAtip", CubeListBuilder.create()
					.texOffs(29, 226).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F),
					PartPose.offset(0F, 0F, 14F));
		
				PartDefinition tailBtip = tailB5.addOrReplaceChild("tailBtip", CubeListBuilder.create()
					.texOffs(28, 241).addBox(-1.5F, -1.5F, 0F, 3F, 3F, 10F),
					PartPose.offset(0F, 0F, 14F));

		return LayerDefinition.create(mesh, 512, 256);
	}

	private static float smooth(float x, float a, float b) {
		float v = Mth.clamp((x - a) / (b - a), 0.0F, 1.0F);
		return v * v * (3.0F - 2.0F * v);
	}

	private static float env(float t, float duration, float in, float out) {
		return smooth(t, 0.0F, in) * (1.0F - smooth(t, duration - out, duration));
	}

	@Override
	public void setupAnim(GhidorahRenderState s) {
		super.setupAnim(s);
		for (Base b : bases) {
			b.reset();
		}
		final float deg = (float) Math.PI / 180F;
		float t = s.ageInTicks;
		GhidorahAbility ability = GhidorahAbility.byId(s.ability);
		float at = s.abilityTime;
		float[] dir = {1.0F, -1.0F}; // links hebt sich mit +zRot, rechts mit -zRot

		// ---- Flügelschlag ----
		float fl = Mth.sin(t * 0.22F);
		float amp = 0.8F + 0.2F * s.speedAmp;
		for (int w = 0; w < 2; w++) {
			wing[w].zRot += dir[w] * fl * amp;
			fore[w].zRot += dir[w] * fl * amp * 0.5F;
			for (int i = 0; i < 4; i++) {
				finger[w][i].zRot += dir[w] * (fl * 0.25F + 0.05F * i * fl);
			}
		}
		float bob = Mth.cos(t * 0.22F) * -3.0F;

		// ---- Beine hängen im Flug ----
		float legSway = Mth.sin(t * 0.05F) * 0.04F;
		thighL.xRot += -0.25F + legSway;
		thighR.xRot += -0.25F - legSway;
		shinL.xRot += 0.35F;
		shinR.xRot += 0.35F;
		footL.xRot += -0.10F;
		footR.xRot += -0.10F;

		// ---- Hälse und Köpfe ----
		for (int k = 0; k < 3; k++) {
			for (int i = 0; i < 4; i++) {
				neck[k][i].yRot += Mth.sin(t * 0.05F + k * 2.0F + i * 0.4F) * 0.05F
					+ Mth.clamp(s.yRot, -45.0F, 45.0F) * deg * 0.25F;
				neck[k][i].xRot += Mth.sin(t * 0.04F + k) * 0.03F + Mth.clamp(s.xRot, -30.0F, 85.0F) * deg * 0.18F;
			}
			head[k].xRot += Mth.clamp(s.xRot, -30.0F, 85.0F) * deg * 0.3F;
			jaw[k].xRot += 0.05F + Mth.sin(t * 0.07F + k) * 0.03F;
		}

		// ---- Schwänze wiegen ----
		for (int k = 0; k < 2; k++) {
			for (int i = 0; i < 6; i++) {
				tail[k][i].yRot += Mth.sin(t * 0.1F - i * 0.5F + k * 1.7F) * 0.06F;
				tail[k][i].xRot += Mth.sin(t * 0.08F - i * 0.4F) * 0.02F;
			}
		}

		float rootPitch = s.bodyPitch;
		float rootYaw = 0.0F;

		// ---- Fähigkeiten ----
		switch (ability) {
			case SCREECH -> {
				float e = env(at, ability.duration, 10.0F, 10.0F);
				for (int k = 0; k < 3; k++) {
					for (int i = 0; i < 4; i++) {
						neck[k][i].xRot += -0.12F * e;
					}
					head[k].xRot += -0.4F * e;
					jaw[k].xRot += (0.9F + 0.06F * Mth.sin(at * 2.1F + k)) * e;
				}
				for (int w = 0; w < 2; w++) {
					wing[w].zRot += dir[w] * 0.4F * e;
				}
				rootPitch += -0.25F * e;
			}
			case GRAVITY_BEAM -> {
				float e = env(at, ability.duration, 25.0F, 12.0F);
				float fire = smooth(at, 30.0F, 34.0F) * e;
				for (int k = 0; k < 3; k++) {
					for (int i = 0; i < 4; i++) {
						neck[k][i].xRot += 0.06F * e;
					}
					jaw[k].xRot += 0.7F * e;
					head[k].xRot += Mth.sin(at * 2.2F + k) * 0.02F * fire;
				}
				for (int w = 0; w < 2; w++) {
					wing[w].zRot += dir[w] * 0.5F * e;
				}
			}
			case WING_BLAST -> {
				float wa;
				if (at < 14.0F) {
					wa = Mth.lerp(smooth(at, 0.0F, 14.0F), 0.0F, 1.0F);
				} else if (at < 22.0F) {
					wa = Mth.lerp(smooth(at, 14.0F, 22.0F), 1.0F, -1.3F);
				} else {
					wa = Mth.lerp(smooth(at, 22.0F, 50.0F), -1.3F, 0.0F);
				}
				for (int w = 0; w < 2; w++) {
					wing[w].zRot += dir[w] * wa;
					fore[w].zRot += dir[w] * wa * 0.6F;
				}
				rootPitch += -0.15F * Math.abs(wa);
			}
			case BITE -> {
				for (int k = 0; k < 3; k++) {
					float start = 8.0F + k * 5.0F;
					float lunge = smooth(at, start, start + 6.0F) * (1.0F - smooth(at, start + 8.0F, start + 22.0F));
					float open = smooth(at, start - 8.0F, start) * (1.0F - smooth(at, start + 6.0F, start + 9.0F));
					for (int i = 0; i < 4; i++) {
						neck[k][i].xRot += 0.18F * lunge;
					}
					jaw[k].xRot += 0.9F * open;
				}
			}
			case TAIL_WHIP -> {
				float e = env(at, ability.duration, 8.0F, 8.0F);
				for (int k = 0; k < 2; k++) {
					for (int i = 0; i < 6; i++) {
						tail[k][i].yRot += Mth.sin(at * 0.30F - i * 0.3F + k * (float) Math.PI) * 0.6F * e;
					}
				}
				rootYaw = Mth.sin(at * 0.3F) * 0.4F * e;
			}
			default -> {
			}
		}
		this.root.xRot = rootPitch;
		this.root.yRot = rootYaw;
		this.root.y = bob;
	}
}
