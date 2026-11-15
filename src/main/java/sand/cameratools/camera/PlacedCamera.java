package sand.cameratools.camera;

/** A camera left at one spot of a world, looking one way. */
public final class PlacedCamera {
	public String name = "";
	public double x;
	public double y;
	public double z;
	public float yaw;
	public float pitch;

	public PlacedCamera() {
	}

	public PlacedCamera(String name, double x, double y, double z, float yaw, float pitch) {
		this.name = name;
		this.x = x;
		this.y = y;
		this.z = z;
		this.yaw = yaw;
		this.pitch = pitch;
	}

	/** After it was read from a file. False when it cannot be used at all. */
	public boolean repair() {
		if (name == null) {
			name = "";
		}
		if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z) || !Float.isFinite(yaw) || !Float.isFinite(pitch)) {
			return false;
		}
		pitch = Math.max(-90, Math.min(90, pitch));
		return true;
	}
}
