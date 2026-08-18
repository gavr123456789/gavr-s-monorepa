package raylib_resize

import "base:runtime"
import "core:fmt"
import rl "vendor:raylib"
import glw "vendor:glfw"
import "vendor:raylib/rlgl"

render :: proc "contextless" () {
	rl.BeginDrawing()
	rl.ClearBackground({0, 0, 0, 0})

	w, h := rl.GetScreenWidth(), rl.GetScreenHeight()
	rl.GuiTextBox({f32(w) / 10, f32(h / 3), f32(w) - f32(w) / 10 * 2, f32(h / 3)}, "Ray Resize", 18, false)

	rlgl.DrawRenderBatchActive()
	rl.SwapScreenBuffer()
}

resize :: proc "c" (handel : glw.WindowHandle) {
	render()
}

main :: proc() {
	rl.InitWindow(640, 480, "Raylib Resize")
	rl.SetWindowState({.WINDOW_RESIZABLE})
	defer rl.CloseWindow()

	glctx := glw.GetCurrentContext()
	glw.SetWindowRefreshCallback(glctx, resize)

	for !rl.WindowShouldClose() {
		rl.PollInputEvents()
		render()
	}
}