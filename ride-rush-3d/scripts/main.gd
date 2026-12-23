extends Node3D

const LANES := [-3.2, 0.0, 3.2]
const SEGMENT_LENGTH := 42.0
const MAX_SEGMENTS := 8
const BIKE_COLORS := [Color("#ff6b18"), Color("#13c7e8"), Color("#a855f7"), Color("#e5e7eb")]
const MAPS := [
	{"name":"NEON CITY", "sky":Color("#101b39"), "road":Color("#202536"), "accent":Color("#00d9ff"), "ground":Color("#10182a")},
	{"name":"DESERT RUN", "sky":Color("#d78a53"), "road":Color("#35302c"), "accent":Color("#ffb347"), "ground":Color("#9a603c")},
	{"name":"ALPINE PASS", "sky":Color("#9ac6d7"), "road":Color("#303944"), "accent":Color("#8cf0e2"), "ground":Color("#476a61")},
	{"name":"NIGHT FOREST", "sky":Color("#101c25"), "road":Color("#252b2d"), "accent":Color("#a3ff65"), "ground":Color("#1d3c30")},
	{"name":"COASTAL HIGHWAY", "sky":Color("#64b5d0"), "road":Color("#303a45"), "accent":Color("#ffe27a"), "ground":Color("#397b85")}
]

var rng := RandomNumberGenerator.new()
var running := false
var paused := false
var game_mode := "ENDLESS RIDE"
var map_index := 0
var bike_index := 0
var speed := 0.0
var distance := 0.0
var score := 0
var coins := 0
var nitro := 100.0
var health := 100.0
var lane_target := 1
var steer := 0.0
var spawn_distance := 0.0
var challenge_time_left := 90.0
var best_score := 0
var owned_bikes := [true, false, false, false]
var segments: Array[Node3D] = []
var hazards: Array[Node3D] = []
var pickups: Array[Node3D] = []
var traffic: Array[Node3D] = []
var bike: Node3D
var camera: Camera3D
var world_env: WorldEnvironment
var hud: CanvasLayer
var menu: Control
var speed_label: Label
var score_label: Label
var coin_label: Label
var nitro_bar: ProgressBar
var health_bar: ProgressBar
var status_label: Label
var music_player: AudioStreamPlayer
var music_phase := 0.0
var music_enabled := true
var sfx_enabled := true
var graphics_quality := 2
var touch_left := false
var touch_right := false
var touch_gas := false
var touch_brake := false
var touch_nitro := false
var prefs := {}

func _ready() -> void:
	process_mode = Node.PROCESS_MODE_ALWAYS
	rng.randomize()
	_load_save()
	_setup_world()
	_setup_bike()
	_build_track()
	_setup_music()
	_setup_hud()
	_show_main_menu()
	Input.set_mouse_mode(Input.MOUSE_MODE_HIDDEN)

func _setup_world() -> void:
	var env := Environment.new()
	env.background_mode = Environment.BG_SKY
	var sky := Sky.new()
	var sky_mat := ProceduralSkyMaterial.new()
	sky_mat.sky_top_color = MAPS[map_index].sky.darkened(0.18)
	sky_mat.sky_horizon_color = MAPS[map_index].sky.lightened(0.2)
	sky_mat.ground_bottom_color = MAPS[map_index].ground.darkened(0.2)
	sky_mat.ground_horizon_color = MAPS[map_index].ground.lightened(0.18)
	sky.sky_material = sky_mat
	env.sky = sky
	env.ambient_light_source = Environment.AMBIENT_SOURCE_COLOR
	env.ambient_light_color = Color(0.72, 0.79, 0.94)
	env.ambient_light_energy = 0.82
	env.reflected_light_source = Environment.REFLECTION_SOURCE_BG
	env.tonemap_mode = Environment.TONE_MAPPER_FILMIC
	env.tonemap_exposure = 1.08
	env.glow_enabled = true
	env.glow_intensity = 0.72
	env.glow_strength = 1.05
	env.glow_bloom = 0.08
	env.fog_enabled = true
	env.fog_light_color = MAPS[map_index].sky.lightened(0.12)
	env.fog_density = 0.006
	env.fog_sun_scatter = 0.16
	env.adjustment_enabled = true
	env.adjustment_brightness = 1.02
	env.adjustment_contrast = 1.12
	env.adjustment_saturation = 1.15
	world_env = WorldEnvironment.new()
	world_env.environment = env
	add_child(world_env)
	var sun := DirectionalLight3D.new()
	sun.rotation_degrees = Vector3(-48, -25, 0)
	sun.light_color = Color("#fff1dc")
	sun.light_energy = 1.45
	sun.shadow_enabled = true
	sun.directional_shadow_max_distance = 110.0
	add_child(sun)
	var fill := DirectionalLight3D.new()
	fill.rotation_degrees = Vector3(-18, 145, 0)
	fill.light_color = Color("#7ebeff")
	fill.light_energy = 0.32
	fill.shadow_enabled = false
	add_child(fill)
	camera = Camera3D.new()
	camera.fov = 72.0
	camera.near = 0.05
	camera.far = 240.0
	camera.position = Vector3(0, 5.2, 10.5)
	camera.rotation_degrees = Vector3(-17, 0, 0)
	camera.current = true
	add_child(camera)

func _mat(color: Color, metallic := 0.0, rough := 0.65, emission := 0.0) -> StandardMaterial3D:
	var m := StandardMaterial3D.new()
	m.albedo_color = color
	m.metallic = metallic
	m.roughness = rough
	if emission > 0.0:
		m.emission_enabled = true
		m.emission = color
		m.emission_energy_multiplier = emission
	return m

func _mesh(parent: Node3D, mesh: Mesh, pos: Vector3, material: Material, scale := Vector3.ONE) -> MeshInstance3D:
	var mi := MeshInstance3D.new()
	mi.mesh = mesh
	mi.position = pos
	mi.scale = scale
	mi.material_override = material
	parent.add_child(mi)
	return mi

func _box(parent: Node3D, pos: Vector3, size: Vector3, surface: Variant, emission := 0.0) -> MeshInstance3D:
	var mesh := BoxMesh.new()
	mesh.size = size
	var surface_material: Material
	if surface is Material:
		surface_material = surface
	elif surface is Color:
		surface_material = _mat(surface, 0.15, 0.5, emission)
	else:
		surface_material = _mat(Color.WHITE, 0.15, 0.5, emission)
	return _mesh(parent, mesh, pos, surface_material)

func _cylinder(parent: Node3D, pos: Vector3, radius: float, height: float, surface: Variant, rot := Vector3.ZERO) -> MeshInstance3D:
	var mesh := CylinderMesh.new()
	mesh.top_radius = radius
	mesh.bottom_radius = radius
	mesh.height = height
	var surface_material: Material
	if surface is Material:
		surface_material = surface
	elif surface is Color:
		surface_material = _mat(surface, 0.55, 0.28)
	else:
		surface_material = _mat(Color.WHITE, 0.55, 0.28)
	var item := _mesh(parent, mesh, pos, surface_material)
	item.rotation_degrees = rot
	return item

func _setup_bike() -> void:
	if is_instance_valid(bike):
		bike.queue_free()
	bike = Node3D.new()
	bike.name = "PlayerMotorcycle"
	add_child(bike)
	var paint := _mat(BIKE_COLORS[bike_index], 0.78, 0.2)
	var dark := _mat(Color("#090d13"), 0.18, 0.82)
	var chrome := _mat(Color("#c6d7e8"), 0.92, 0.18)
	var carbon := _mat(Color("#202a36"), 0.45, 0.3)
	var glow := _mat(Color("#ff4b1f"), 0.25, 0.25, 2.8)
	var rubber := _mat(Color("#080a0d"), 0.05, 0.96)
	for wheel_z in [0.78, -0.86]:
		var tire_mesh := CylinderMesh.new()
		tire_mesh.top_radius = 0.43
		tire_mesh.bottom_radius = 0.43
		tire_mesh.height = 0.24
		tire_mesh.radial_segments = 32
		var tire := _mesh(bike, tire_mesh, Vector3(0, 0.48, wheel_z), rubber)
		tire.rotation_degrees.z = 90
		var rim_mesh := CylinderMesh.new()
		rim_mesh.top_radius = 0.29
		rim_mesh.bottom_radius = 0.29
		rim_mesh.height = 0.245
		rim_mesh.radial_segments = 32
		var rim := _mesh(bike, rim_mesh, Vector3(0, 0.48, wheel_z), chrome)
		rim.rotation_degrees.z = 90
		var hub_mesh := CylinderMesh.new()
		hub_mesh.top_radius = 0.105
		hub_mesh.bottom_radius = 0.105
		hub_mesh.height = 0.27
		var hub := _mesh(bike, hub_mesh, Vector3(0, 0.48, wheel_z), dark)
		hub.rotation_degrees.z = 90
		var disc_mesh := CylinderMesh.new()
		disc_mesh.top_radius = 0.205
		disc_mesh.bottom_radius = 0.205
		disc_mesh.height = 0.255
		var disc := _mesh(bike, disc_mesh, Vector3(0.13, 0.48, wheel_z), _mat(Color("#788797"), 0.9, 0.32))
		disc.rotation_degrees.z = 90
	_box(bike, Vector3(0, 0.88, 0.0), Vector3(0.34, 0.24, 1.38), carbon)
	_box(bike, Vector3(0, 1.02, -0.28), Vector3(0.55, 0.42, 0.72), paint)
	var tank := SphereMesh.new()
	_mesh(bike, tank, Vector3(0, 1.13, -0.12), paint, Vector3(0.38, 0.34, 0.55))
	_box(bike, Vector3(0, 1.2, 0.5), Vector3(0.4, 0.16, 0.62), dark)
	_box(bike, Vector3(0, 0.79, 0.88), Vector3(0.16, 0.55, 0.16), chrome)
	_box(bike, Vector3(0, 0.84, -0.89), Vector3(0.16, 0.58, 0.16), chrome)
	_box(bike, Vector3(0, 1.35, -0.45), Vector3(0.42, 0.1, 0.18), chrome)
	_box(bike, Vector3(0, 1.42, -0.47), Vector3(0.34, 0.08, 0.12), glow)
	_box(bike, Vector3(0, 1.11, 0.88), Vector3(0.42, 0.13, 0.12), glow)
	_cylinder(bike, Vector3(-0.37, 0.74, -0.18), 0.09, 0.88, chrome, Vector3(90, 0, 0))
	_cylinder(bike, Vector3(0.37, 0.74, -0.18), 0.09, 0.88, chrome, Vector3(90, 0, 0))
	_cylinder(bike, Vector3(0, 1.43, -0.18), 0.035, 0.92, chrome, Vector3(0, 0, 90))
	_cylinder(bike, Vector3(-0.36, 0.68, 0.35), 0.075, 0.72, carbon)
	_cylinder(bike, Vector3(0.36, 0.68, 0.35), 0.075, 0.72, carbon)
	_cylinder(bike, Vector3(0.31, 0.87, 0.35), 0.09, 0.82, chrome, Vector3(90, 0, 0))
	var rider_body := CapsuleMesh.new()
	_mesh(bike, rider_body, Vector3(0, 1.62, 0.02), _mat(Color("#202a36"), 0.2, 0.48), Vector3(0.55, 0.72, 0.42))
	var rider_head := SphereMesh.new()
	_mesh(bike, rider_head, Vector3(0, 2.12, -0.24), paint, Vector3(0.38, 0.42, 0.38))
	_box(bike, Vector3(0, 2.1, -0.03), Vector3(0.32, 0.13, 0.07), chrome)
	_box(bike, Vector3(-0.34, 1.58, -0.18), Vector3(0.13, 0.48, 0.16), carbon)
	_box(bike, Vector3(0.34, 1.58, -0.18), Vector3(0.13, 0.48, 0.16), carbon)
	_box(bike, Vector3(-0.25, 1.19, 0.48), Vector3(0.16, 0.18, 0.52), dark)
	_box(bike, Vector3(0.25, 1.19, 0.48), Vector3(0.16, 0.18, 0.52), dark)
	_cylinder(bike, Vector3(0.43, 0.72, 0.03), 0.065, 0.72, chrome, Vector3(0, 0, 90))
	_cylinder(bike, Vector3(-0.43, 0.72, 0.03), 0.065, 0.72, chrome, Vector3(0, 0, 90))
	var headlamp := OmniLight3D.new()
	headlamp.position = Vector3(0, 1.42, -0.72)
	headlamp.light_color = Color("#b9e5ff")
	headlamp.light_energy = 1.6
	headlamp.omni_range = 14.0
	headlamp.shadow_enabled = false
	bike.add_child(headlamp)
	var tail_light := OmniLight3D.new()
	tail_light.position = Vector3(0, 1.1, 1.0)
	tail_light.light_color = Color("#ff2d24")
	tail_light.light_energy = 0.8
	tail_light.omni_range = 4.0
	bike.add_child(tail_light)
	bike.position = Vector3(0, 0, 0)

func _build_track() -> void:
	for s in segments:
		s.queue_free()
	segments.clear()
	for i in range(MAX_SEGMENTS):
		var seg := _make_segment()
		seg.position.z = -float(i) * SEGMENT_LENGTH
		add_child(seg)
		segments.append(seg)

func _add_tree(parent: Node3D, x: float, z: float, height: float, foliage: Color) -> void:
	_cylinder(parent, Vector3(x, height * 0.31, z), 0.16, height * 0.62, Color("#60412f"))
	var crown := SphereMesh.new()
	_mesh(parent, crown, Vector3(x, height * 0.78, z), _mat(foliage, 0.05, 0.86), Vector3(height * 0.31, height * 0.37, height * 0.31))
	var crown2 := SphereMesh.new()
	_mesh(parent, crown2, Vector3(x - 0.22, height * 0.96, z + 0.12), _mat(foliage.lightened(0.12), 0.02, 0.9), Vector3(height * 0.2, height * 0.23, height * 0.2))

func _add_city_block(parent: Node3D, x: float, z: float) -> void:
	var width := rng.randf_range(3.2, 5.4)
	var height := rng.randf_range(8.0, 18.0)
	_box(parent, Vector3(x, height * 0.5, z), Vector3(width, height, 4.5), Color("#16253b"))
	_box(parent, Vector3(x, height + 0.12, z), Vector3(width * 0.42, 0.24, 4.7), Color("#263b58"), 0.15)
	for floor_index in range(2, int(height) - 1, 4):
		for window_x in [-0.72, 0.72]:
			_box(parent, Vector3(x + window_x, float(floor_index), z - 2.29), Vector3(0.48, 0.9, 0.05), Color("#55c9ec") if rng.randf() > 0.45 else Color("#ffb45c"), 0.55)

func _add_cactus(parent: Node3D, x: float, z: float) -> void:
	_cylinder(parent, Vector3(x, 1.15, z), 0.22, 2.3, Color("#39714e"))
	_box(parent, Vector3(x - 0.27, 1.05, z), Vector3(0.52, 0.16, 0.16), Color("#39714e"))
	_box(parent, Vector3(x - 0.5, 1.28, z), Vector3(0.16, 0.62, 0.16), Color("#39714e"))
	_box(parent, Vector3(x + 0.24, 1.35, z), Vector3(0.48, 0.16, 0.16), Color("#39714e"))
	_box(parent, Vector3(x + 0.44, 1.58, z), Vector3(0.16, 0.5, 0.16), Color("#39714e"))

func _add_palm(parent: Node3D, x: float, z: float) -> void:
	_cylinder(parent, Vector3(x, 2.1, z), 0.2, 4.2, Color("#79543a"), Vector3(0, 0, -5))
	for angle in range(0, 360, 60):
		var frond := _box(parent, Vector3(x, 4.0, z), Vector3(0.18, 0.12, 2.3), Color("#287a55"))
		frond.rotation_degrees.y = float(angle)
		frond.rotation_degrees.x = -18.0

func _make_segment() -> Node3D:
	var seg := Node3D.new()
	var palette: Dictionary = MAPS[map_index]
	var road_material := _mat(palette.road, 0.18, 0.92)
	var ground_material := _mat(palette.ground, 0.02, 1.0)
	var road := BoxMesh.new()
	road.size = Vector3(10.5, 0.5, SEGMENT_LENGTH)
	_mesh(seg, road, Vector3(0, -0.28, -SEGMENT_LENGTH / 2), road_material)
	var terrain := BoxMesh.new()
	terrain.size = Vector3(34, 0.25, SEGMENT_LENGTH)
	_mesh(seg, terrain, Vector3(-5.5, -0.32, -SEGMENT_LENGTH / 2), ground_material)
	_mesh(seg, terrain, Vector3(5.5, -0.32, -SEGMENT_LENGTH / 2), ground_material)
	for x in [-1.6, 1.6]:
		for z in range(0, int(SEGMENT_LENGTH), 8):
			_box(seg, Vector3(x, -0.005, -float(z)), Vector3(0.1, 0.035, 3.1), Color("#f4f7fb"), 0.12)
	for side in [-1, 1]:
		_box(seg, Vector3(side * 5.02, 0.1, -SEGMENT_LENGTH / 2), Vector3(0.2, 0.48, SEGMENT_LENGTH), palette.accent, 0.55)
		_box(seg, Vector3(side * 5.22, 0.35, -SEGMENT_LENGTH / 2), Vector3(0.09, 0.1, SEGMENT_LENGTH), Color("#d3e1ef"), 0.2)
		for post_z in range(2, int(SEGMENT_LENGTH), 9):
			_box(seg, Vector3(side * 5.22, 0.2, -float(post_z)), Vector3(0.13, 0.82, 0.16), Color("#8c9aaa"))
		for j in range(3):
			var z := -float(j) * 13.0 - 5.0
			var x: float = float(side) * rng.randf_range(9.0, 15.0)
			match map_index:
				0:
					_add_city_block(seg, x, z)
					_box(seg, Vector3(side * 7.5, 2.1, z), Vector3(0.15, 4.2, 0.15), Color("#00bce8"), 0.8)
				1:
					var dune := SphereMesh.new()
					_mesh(seg, dune, Vector3(x, -0.1, z), _mat(Color("#bd7b4f"), 0.0, 1.0), Vector3(3.8, 1.7, 4.0))
					if j == 1:
						_add_cactus(seg, x + side * 2.2, z - 1.5)
				2:
					_add_tree(seg, x, z, rng.randf_range(7.0, 11.0), Color("#527d83"))
					_box(seg, Vector3(x + side * 1.8, 1.0, z), Vector3(2.2, 1.8, 2.0), Color("#657580"))
				3:
					_add_tree(seg, x, z, rng.randf_range(6.0, 10.0), Color("#226044"))
				4:
					_add_palm(seg, x, z)
					_box(seg, Vector3(x + side * 2.0, 0.15, z), Vector3(3.5, 0.2, 4.0), Color("#277c97"))
	return seg

func _setup_music() -> void:
	var stream := AudioStreamGenerator.new()
	stream.mix_rate = 22050
	stream.buffer_length = 0.35
	music_player = AudioStreamPlayer.new()
	music_player.stream = stream
	music_player.volume_db = -13.0
	add_child(music_player)
	if music_enabled:
		music_player.play()

func _feed_music() -> void:
	if not music_enabled or not music_player.playing:
		return
	var playback := music_player.get_stream_playback() as AudioStreamGeneratorPlayback
	if playback == null:
		return
	var frames := playback.get_frames_available()
	var sample_rate := 22050.0
	for i in range(frames):
		var t := music_phase
		var beat := fmod(t, 1.6)
		var bass_freq := 55.0 if beat < 0.8 else 65.4
		var music_notes: Array[float] = [220.0, 261.63, 329.63, 392.0]
		var lead_freq: float = music_notes[int(floor(t * 2.5)) % 4]
		var envelope := 0.65 + 0.35 * sin(t * 3.14159)
		var sample := sin(TAU * bass_freq * t) * 0.11 + sin(TAU * lead_freq * t) * 0.045 * envelope
		sample += sin(TAU * 110.0 * t) * 0.025
		playback.push_frame(Vector2(sample, sample))
		music_phase += 1.0 / sample_rate

func _setup_hud() -> void:
	hud = CanvasLayer.new()
	add_child(hud)
	var root := Control.new()
	root.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	hud.add_child(root)
	var top := HBoxContainer.new()
	top.anchor_left = 0.025
	top.anchor_right = 0.975
	top.anchor_top = 0.025
	top.anchor_bottom = 0.14
	root.add_child(top)
	speed_label = _label("000 KM/H", 30)
	score_label = _label("SCORE 0", 22)
	coin_label = _label("◆ 0", 22)
	top.add_child(speed_label)
	top.add_child(score_label)
	top.add_child(coin_label)
	var bars := VBoxContainer.new()
	bars.anchor_left = 0.025
	bars.anchor_top = 0.15
	bars.anchor_right = 0.28
	bars.anchor_bottom = 0.28
	root.add_child(bars)
	nitro_bar = ProgressBar.new()
	nitro_bar.max_value = 100
	nitro_bar.value = 100
	nitro_bar.custom_minimum_size.y = 14
	bars.add_child(_label("NITRO", 12))
	bars.add_child(nitro_bar)
	health_bar = ProgressBar.new()
	health_bar.max_value = 100
	health_bar.value = 100
	health_bar.custom_minimum_size.y = 10
	bars.add_child(_label("BIKE CONDITION", 12))
	bars.add_child(health_bar)
	status_label = _label("", 20)
	status_label.anchor_left = 0.3
	status_label.anchor_right = 0.7
	status_label.anchor_top = 0.18
	status_label.anchor_bottom = 0.28
	status_label.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	root.add_child(status_label)
	_add_touch_controls(root)
	_build_menu(root)

func _label(text_value: String, size: int) -> Label:
	var l := Label.new()
	l.text = text_value
	l.add_theme_font_size_override("font_size", size)
	l.add_theme_color_override("font_color", Color("#f7fbff"))
	l.add_theme_color_override("font_shadow_color", Color(0, 0, 0, 0.8))
	l.add_theme_constant_override("shadow_offset_x", 2)
	l.add_theme_constant_override("shadow_offset_y", 2)
	return l

func _add_touch_controls(root: Control) -> void:
	var left := _button("◀", Vector2(84, 76), Color("#17304c"))
	left.anchor_left = 0.035
	left.anchor_top = 0.78
	left.pressed.connect(func(): _change_lane(-1))
	root.add_child(left)
	var right := _button("▶", Vector2(84, 76), Color("#17304c"))
	right.anchor_left = 0.12
	right.anchor_top = 0.78
	right.pressed.connect(func(): _change_lane(1))
	root.add_child(right)
	var gas := _button("GAS", Vector2(112, 78), Color("#d84b18"))
	gas.anchor_left = 0.84
	gas.anchor_top = 0.77
	gas.button_down.connect(func(): touch_gas = true)
	gas.button_up.connect(func(): touch_gas = false)
	root.add_child(gas)
	var brake := _button("BRAKE", Vector2(88, 60), Color("#35475b"))
	brake.anchor_left = 0.74
	brake.anchor_top = 0.81
	brake.button_down.connect(func(): touch_brake = true)
	brake.button_up.connect(func(): touch_brake = false)
	root.add_child(brake)
	var boost := _button("NITRO ⚡", Vector2(110, 54), Color("#087fbd"))
	boost.anchor_left = 0.84
	boost.anchor_top = 0.66
	boost.button_down.connect(func(): touch_nitro = true)
	boost.button_up.connect(func(): touch_nitro = false)
	root.add_child(boost)
	var pause_button := _button("Ⅱ", Vector2(54, 48), Color("#25364b"))
	pause_button.anchor_left = 0.94
	pause_button.anchor_top = 0.04
	pause_button.pressed.connect(func():
		paused = not paused
		status_label.text = "PAUSED" if paused else ""
	)
	root.add_child(pause_button)
	for c in root.get_children():
		if c is Button:
			c.visible = false

func _button(text_value: String, size: Vector2, color: Color) -> Button:
	var b := Button.new()
	b.text = text_value
	b.custom_minimum_size = size
	b.add_theme_font_size_override("font_size", 19)
	b.add_theme_color_override("font_color", Color.WHITE)
	var style := StyleBoxFlat.new()
	style.bg_color = color
	style.corner_radius_top_left = 18
	style.corner_radius_top_right = 18
	style.corner_radius_bottom_left = 18
	style.corner_radius_bottom_right = 18
	style.border_width_left = 2
	style.border_width_right = 2
	style.border_width_top = 2
	style.border_width_bottom = 2
	style.border_color = Color(1, 1, 1, 0.25)
	b.add_theme_stylebox_override("normal", style)
	b.add_theme_stylebox_override("hover", style)
	b.add_theme_stylebox_override("pressed", style)
	return b

func _build_menu(root: Control) -> void:
	menu = Control.new()
	menu.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	root.add_child(menu)
	var shade := ColorRect.new()
	shade.color = Color(0.015, 0.025, 0.05, 0.88)
	shade.set_anchors_and_offsets_preset(Control.PRESET_FULL_RECT)
	menu.add_child(shade)
	var title := _label("RIDE RUSH", 54)
	title.anchor_left = 0.18
	title.anchor_right = 0.82
	title.anchor_top = 0.09
	title.anchor_bottom = 0.22
	title.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	title.add_theme_color_override("font_color", Color("#ff8a32"))
	menu.add_child(title)
	var sub := _label("3D  •  MOTORCYCLE RACING", 18)
	sub.anchor_left = 0.18
	sub.anchor_right = 0.82
	sub.anchor_top = 0.21
	sub.anchor_bottom = 0.28
	sub.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	menu.add_child(sub)
	var start := _button("START RIDE", Vector2(260, 62), Color("#e85d18"))
	start.anchor_left = 0.5
	start.anchor_top = 0.38
	start.position = Vector2(-130, 0)
	start.pressed.connect(_start_game)
	menu.add_child(start)
	var challenge := _button("TIME CHALLENGE", Vector2(210, 50), Color("#145b82"))
	challenge.anchor_left = 0.5
	challenge.anchor_top = 0.51
	challenge.position = Vector2(-105, 0)
	challenge.pressed.connect(func(): game_mode = "TIME CHALLENGE"; _start_game())
	menu.add_child(challenge)
	var garage := _button("GARAGE", Vector2(130, 46), Color("#35475b"))
	garage.anchor_left = 0.5
	garage.anchor_top = 0.62
	garage.position = Vector2(-140, 0)
	garage.pressed.connect(_show_garage)
	menu.add_child(garage)
	var maps := _button("CHANGE MAP", Vector2(130, 46), Color("#35475b"))
	maps.anchor_left = 0.5
	maps.anchor_top = 0.62
	maps.position = Vector2(10, 0)
	maps.pressed.connect(_cycle_map)
	menu.add_child(maps)
	var settings := _button("SETTINGS", Vector2(150, 42), Color("#25364b"))
	settings.anchor_left = 0.5
	settings.anchor_top = 0.73
	settings.position = Vector2(-75, 0)
	settings.pressed.connect(_show_settings)
	menu.add_child(settings)
	var best := _label("BEST DISTANCE  %d m     •     COINS  %d" % [best_score, coins], 15)
	best.anchor_left = 0.2
	best.anchor_right = 0.8
	best.anchor_top = 0.88
	best.anchor_bottom = 0.95
	best.horizontal_alignment = HORIZONTAL_ALIGNMENT_CENTER
	menu.add_child(best)
	_set_game_controls(false)

func _set_game_controls(show_controls: bool) -> void:
	if hud == null:
		return
	var root := hud.get_child(0)
	for c in root.get_children():
		if c is Button:
			c.visible = show_controls

func _start_game() -> void:
	running = true
	paused = false
	speed = 0.0
	distance = 0.0
	score = 0
	nitro = 100.0
	health = 100.0
	spawn_distance = 0.0
	challenge_time_left = 90.0
	lane_target = 1
	for h in hazards + pickups + traffic:
		if is_instance_valid(h):
			h.queue_free()
	hazards.clear()
	pickups.clear()
	traffic.clear()
	menu.visible = false
	_set_game_controls(true)
	status_label.text = game_mode
	await get_tree().create_timer(1.2).timeout
	status_label.text = ""

func _show_main_menu() -> void:
	running = false
	paused = false
	menu.visible = true
	_set_game_controls(false)
	camera.position = Vector3(0, 5.4, 10.5)
	camera.look_at(Vector3(0, 1.0, -8))

func _show_garage() -> void:
	var next := (bike_index + 1) % BIKE_COLORS.size()
	if owned_bikes[next]:
		bike_index = next
	elif coins >= 250:
		coins -= 250
		owned_bikes[next] = true
		bike_index = next
	_save_game()
	_setup_bike()
	_show_toast("BIKE SELECTED  •  %d / 4" % (bike_index + 1))

func _cycle_map() -> void:
	map_index = (map_index + 1) % MAPS.size()
	_build_track()
	var palette: Dictionary = MAPS[map_index]
	var env := world_env.environment
	env.background_color = palette.sky
	var sky := env.sky.sky_material as ProceduralSkyMaterial
	sky.sky_top_color = palette.sky
	sky.sky_horizon_color = palette.sky.lightened(0.18)
	sky.ground_bottom_color = palette.ground
	sky.ground_horizon_color = palette.ground.lightened(0.12)
	_show_toast(str(palette.name))

func _show_settings() -> void:
	music_enabled = not music_enabled
	if music_enabled and not music_player.playing:
		music_player.play()
	elif not music_enabled:
		music_player.stop()
	graphics_quality = (graphics_quality + 1) % 3
	world_env.environment.glow_enabled = graphics_quality > 0
	world_env.environment.tonemap_mode = Environment.TONE_MAPPER_FILMIC if graphics_quality > 1 else Environment.TONE_MAPPER_LINEAR
	_show_toast("MUSIC %s  •  GRAPHICS %s" % ["ON" if music_enabled else "OFF", ["LOW", "MEDIUM", "HIGH"][graphics_quality]])
	_save_game()

func _show_toast(message: String) -> void:
	status_label.text = message
	get_tree().create_timer(1.5).timeout.connect(func():
		if is_instance_valid(status_label):
			status_label.text = ""
	)

func _change_lane(direction: int) -> void:
	if not running or paused:
		return
	lane_target = clampi(lane_target + direction, 0, 2)

func _spawn_obstacle() -> void:
	var obstacle := Node3D.new()
	var lane := rng.randi_range(0, 2)
	obstacle.position = Vector3(LANES[lane], 0, -105.0)
	add_child(obstacle)
	var color := Color("#e54b35") if rng.randf() > 0.35 else Color("#ffbd38")
	_box(obstacle, Vector3(0, 0.9, 0), Vector3(1.45, 1.8, 1.4), color)
	_box(obstacle, Vector3(0, 1.95, 0), Vector3(1.1, 0.18, 0.16), Color("#fff0bc"), 1.4)
	hazards.append(obstacle)

func _spawn_coin() -> void:
	var pickup := Node3D.new()
	pickup.position = Vector3(LANES[rng.randi_range(0, 2)], 1.2, -105.0)
	add_child(pickup)
	var coin := _cylinder(pickup, Vector3.ZERO, 0.42, 0.12, Color("#ffcc33"), Vector3(90, 0, 0))
	coin.material_override = _mat(Color("#ffcc33"), 0.8, 0.15, 1.2)
	pickups.append(pickup)

func _spawn_traffic() -> void:
	var car := Node3D.new()
	car.position = Vector3(LANES[rng.randi_range(0, 2)], 0, -110.0)
	add_child(car)
	var paint := _mat([Color("#27a7d9"), Color("#c13b55"), Color("#d9dfe8"), Color("#7d59ce")][rng.randi_range(0, 3)], 0.55, 0.28)
	_box(car, Vector3(0, 0.7, 0), Vector3(1.6, 1.1, 2.8), paint)
	_box(car, Vector3(0, 1.25, -0.25), Vector3(1.35, 0.55, 1.3), _mat(Color("#243a50"), 0.4, 0.15))
	for x in [-0.6, 0.6]:
		_box(car, Vector3(x, 0.25, 1.35), Vector3(0.25, 0.25, 0.1), _mat(Color("#ff3333"), 0, 0.2, 1.5))
	traffic.append(car)

func _process(delta: float) -> void:
	_feed_music()
	if not running or paused:
		return
	var target_speed := 34.0
	if touch_gas:
		target_speed = 58.0
	elif touch_brake:
		target_speed = 16.0
	if touch_nitro and nitro > 0.0:
		target_speed += 30.0
		nitro = maxf(0.0, nitro - 34.0 * delta)
	else:
		nitro = minf(100.0, nitro + 8.0 * delta)
	speed = move_toward(speed, target_speed, 23.0 * delta)
	var forward := speed * delta
	distance += forward
	if game_mode == "TIME CHALLENGE":
		challenge_time_left = maxf(0.0, challenge_time_left - delta)
		status_label.text = "TIME LEFT  %02d" % int(ceil(challenge_time_left))
		if challenge_time_left <= 0.0:
			_end_game()
			return
	score = int(distance * 1.7) + coins * 25
	spawn_distance += forward
	if spawn_distance > 22.0:
		spawn_distance = 0.0
		_spawn_obstacle()
		if rng.randf() > 0.3:
			_spawn_coin()
		if rng.randf() > 0.52:
			_spawn_traffic()
	for seg in segments:
		seg.position.z += forward
		if seg.position.z > SEGMENT_LENGTH:
			seg.position.z -= SEGMENT_LENGTH * MAX_SEGMENTS
	for h in hazards:
		h.position.z += forward
		if absf(h.position.z) < 1.2 and absf(h.position.x - bike.position.x) < 1.45:
			health -= 45.0 * delta
			speed = minf(speed, 15.0)
	for p in pickups:
		p.position.z += forward
		p.rotate_y(delta * 3.5)
		if absf(p.position.z) < 1.5 and absf(p.position.x - bike.position.x) < 1.5:
			coins += 1
			nitro = minf(100.0, nitro + 12.0)
			p.queue_free()
	for t in traffic:
		t.position.z += forward * 0.83
		if absf(t.position.z) < 1.5 and absf(t.position.x - bike.position.x) < 1.5:
			health -= 30.0 * delta
	for arr in [hazards, pickups, traffic]:
		for item in arr:
			if not is_instance_valid(item) or item.position.z > 18:
				arr.erase(item)
				if is_instance_valid(item):
					item.queue_free()
	var target_x: float = float(LANES[lane_target])
	bike.position.x = move_toward(bike.position.x, target_x, 8.5 * delta)
	bike.rotation.z = lerp_angle(bike.rotation.z, -((target_x - bike.position.x) * 0.12), delta * 5.0)
	bike.position.y = sin(Time.get_ticks_msec() * 0.012) * 0.035
	camera.position = camera.position.lerp(Vector3(bike.position.x * 0.35, 5.0, 10.8), delta * 2.2)
	camera.look_at(Vector3(bike.position.x * 0.55, 1.0, -8.5))
	speed_label.text = "%03d KM/H" % int(speed * 3.2)
	score_label.text = "SCORE  %07d" % score
	coin_label.text = "◆ %d" % coins
	nitro_bar.value = nitro
	health_bar.value = health
	if health <= 0.0:
		_end_game()

func _end_game() -> void:
	running = false
	best_score = maxi(best_score, int(distance))
	_save_game()
	menu.visible = true
	_set_game_controls(false)
	status_label.text = "CRASH!  DISTANCE %d m  •  SCORE %d" % [int(distance), score]
	var title := menu.get_child(1) as Label
	title.text = "RIDE OVER"
	var sub := menu.get_child(2) as Label
	sub.text = "DISTANCE %d M   •   SCORE %d" % [int(distance), score]
	(menu.get_child(3) as Button).text = "RIDE AGAIN"

func _unhandled_input(event: InputEvent) -> void:
	if event is InputEventKey and event.pressed:
		match event.keycode:
			KEY_LEFT, KEY_A: _change_lane(-1)
			KEY_RIGHT, KEY_D: _change_lane(1)
			KEY_UP, KEY_W: touch_gas = true
			KEY_DOWN, KEY_S: touch_brake = true
			KEY_SPACE: touch_nitro = true
			KEY_ESCAPE:
				if running:
					paused = not paused
					status_label.text = "PAUSED" if paused else ""
					pass
	if event is InputEventKey and not event.pressed:
		if event.keycode in [KEY_UP, KEY_W]: touch_gas = false
		if event.keycode in [KEY_DOWN, KEY_S]: touch_brake = false
		if event.keycode == KEY_SPACE: touch_nitro = false

func _load_save() -> void:
	var cfg := ConfigFile.new()
	if cfg.load("user://ride_rush.cfg") == OK:
		coins = int(cfg.get_value("save", "coins", 0))
		best_score = int(cfg.get_value("save", "best", 0))
		bike_index = int(cfg.get_value("save", "bike", 0))
		map_index = int(cfg.get_value("save", "map", 0))
		owned_bikes = cfg.get_value("save", "owned", [true, false, false, false])

func _save_game() -> void:
	var cfg := ConfigFile.new()
	cfg.set_value("save", "coins", coins)
	cfg.set_value("save", "best", best_score)
	cfg.set_value("save", "bike", bike_index)
	cfg.set_value("save", "map", map_index)
	cfg.set_value("save", "owned", owned_bikes)
	cfg.save("user://ride_rush.cfg")
