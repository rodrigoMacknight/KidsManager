# Main Menu Assets Needed

The main menu is now implemented with cute design! It has **fallback programmatic buttons** that work right now, but for the full design shown in `main-screen-to-be.png`, you need to add these assets:

## Required Assets

Add these files to `core/assets/`:

### 1. Background & Logo
- **`menu_background.png`** — The cute nursery scene with toys and furniture
- **`menu_logo.png`** — "BILLIONAIRES BABYSITTER" logo/title

### 2. Button Textures (Optional but recommended)
- **`button_up.png`** — Normal button state (420x90px, rounded 24px radius)
- **`button_hover.png`** — Hover/over state (slightly brighter)
- **`button_down.png`** — Pressed state (slightly darker)

## Button Specifications

If creating button textures manually:
- **Size:** 420px × 90px
- **Border radius:** 24px
- **Colors:** Soft blue gradient (#4080D8 base)
- **Style:** Rounded, soft shadow, cute aesthetic
- **Text:** White, centered

## Current State

✅ **Working now:**
- Background color #EEDFCB (beige/cream)
- Programmatic rounded blue buttons (420x90)
- Hover animation (1.05x scale on hover)
- 4 buttons: Start Game, Continue, Options, Exit

⏳ **Will work when you add assets:**
- Cute nursery background scene
- "BILLIONAIRES BABYSITTER" logo
- Custom button textures with proper styling

## How to Add Assets

1. **Export images from your design tool** (Figma/Photoshop/etc.)
2. **Place in** `C:\dev\KidsManager\core\assets\`
3. **Restart game** — assets will load automatically!

## Fallback Behavior

The code automatically falls back to programmatic buttons if assets are missing. You'll see console messages:
```
menu_background.png not found, using fallback
menu_logo.png not found, using fallback
```

This means the game works NOW but will look better once you add the assets!

## Next Steps

1. Create/export the 3 main assets (background, logo, buttons)
2. Drop them into `core/assets/`
3. Restart the game
4. Enjoy the cute menu! 🎮✨
