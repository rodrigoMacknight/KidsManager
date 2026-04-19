# Image Generation Pipeline

Batch-generates all 66 game images (3 archetype cards + 63 trait icons) using Stable Diffusion locally on your RTX 5070.

## Setup (one-time, ~15 minutes)

### 1. Install Stable Diffusion WebUI Forge

Forge is a faster, optimized fork of A1111. Best option for modern NVIDIA GPUs.

1. Go to: https://github.com/lllyasviel/stable-diffusion-webui-forge
2. Download the one-click installer package from Releases
3. Extract somewhere (e.g. `C:\sd-forge\`)
4. Run `webui-user.bat` — it will download dependencies on first launch
5. **Important**: Edit `webui-user.bat` and add `--api` to the `COMMANDLINE_ARGS` line:
   ```
   set COMMANDLINE_ARGS=--api
   ```
   This enables the API that our script calls.

### 2. Download the SD 1.5 base model

Most pixel art LoRAs are trained on SD 1.5 (not SDXL). You need a 1.5-based checkpoint:

1. Download **Deliberate v2** (good general-purpose SD 1.5 model):
   https://civitai.com/models/4823/deliberate
   - Or any SD 1.5 checkpoint you prefer
2. Place the `.safetensors` file in: `<forge-dir>/models/Stable-diffusion/`
3. In the Forge UI, select it from the checkpoint dropdown at the top

### 3. Download a pixel art LoRA

1. Go to CivitAI and search for "pixel art" LoRAs:
   - **Recommended**: https://civitai.com/models/120096/pixel-art-xl (check for SD 1.5 version)
   - Alternative: search "pixel art icon" or "pixel art game" on CivitAI
   - Pick one that shows clean 64x64-style icons in its examples
2. Download the `.safetensors` file
3. **Rename it to `pixel_art.safetensors`** (must match the script's `LORA_NAME`)
4. Place it in: `<forge-dir>/models/Lora/`

If you use a different LoRA filename, pass `--lora <name>` when running the script.

### 4. Install Python dependencies

```powershell
cd C:\dev\KidsManager\tools\image-gen
pip install -r requirements.txt
```

## Usage

### Start Forge first

Make sure SD WebUI Forge is running with `--api` enabled. You should see:
```
Running on local URL: http://127.0.0.1:7860
```

### Generate images

```powershell
cd C:\dev\KidsManager\tools\image-gen

# Preview what will be generated (no API calls)
python generate_all.py --dry-run

# Generate everything (3 archetype cards + 63 trait icons)
python generate_all.py

# Generate only archetype cards
python generate_all.py --only archetypes

# Generate only trait icons
python generate_all.py --only traits

# Generate one specific group
python generate_all.py --group nurturer_tier1
python generate_all.py --group schemer_tier3

# Tweak generation parameters
python generate_all.py --steps 35 --seed 42 --lora-weight 0.9
```

### Available trait groups

| Group | Count | Archetype |
|-------|-------|-----------|
| `nurturer_tier1` | 7 | Nurturer |
| `nurturer_tier2` | 7 | Nurturer |
| `nurturer_tier3` | 7 | Nurturer |
| `investor_tier1` | 7 | Investor |
| `investor_tier2` | 7 | Investor |
| `investor_tier3` | 7 | Investor |
| `schemer_tier1` | 7 | Schemer |
| `schemer_tier2` | 7 | Schemer |
| `schemer_tier3` | 7 | Schemer |

### Output

Images are saved to two locations:
- `tools/image-gen/output/` — working copies for review
- `core/assets/archetypes/` and `core/assets/traits/` — game-ready assets

## Tweaking Results

If the images don't look right:

| Problem | Fix |
|---------|-----|
| Too stylized / not pixel-art enough | Increase `--lora-weight` (try 0.9 or 1.0) |
| Too rigid / distorted | Decrease `--lora-weight` (try 0.6) |
| Want consistency across icons | Set a fixed `--seed 42` |
| Icons too detailed | Lower `--steps` to 20 |
| Icons too simple | Raise `--steps` to 35-40 |
| Wrong LoRA file | Pass `--lora your_lora_name` (no .safetensors extension) |

You can also edit `prompts.json` directly to tweak individual prompts.

## Sprite Sheet Generation (future)

SD can generate sprite sheets for walk animations, but it needs:
- A sprite sheet LoRA (search CivitAI for "sprite sheet" or "character sheet")
- ControlNet for consistent poses
- More post-processing (slicing the sheet into frames)

This is doable but more involved than single icons. We can add a `generate_sprites.py` later when needed.

## File Structure

```
tools/image-gen/
  README.md            # this file
  requirements.txt     # Python deps
  prompts.json         # all prompts (edit to tweak)
  generate_all.py      # main generation script
  output/
    archetypes/        # generated archetype cards
    traits/            # generated trait icons
```
