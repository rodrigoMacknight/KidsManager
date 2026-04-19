"""
Batch image generator for KidsManager archetypes & trait icons.
Calls the Stable Diffusion WebUI API (works with Forge and A1111).

Prerequisites:
  1. SD WebUI Forge running at http://127.0.0.1:7860 (default)
  2. SD 1.5 base model loaded
  3. Pixel art LoRA installed (see README.md)

Usage:
  python generate_all.py                   # generate everything
  python generate_all.py --only archetypes # just archetype cards
  python generate_all.py --only traits     # just trait icons
  python generate_all.py --group nurturer_tier1  # one trait group
  python generate_all.py --dry-run         # show what would generate
"""

import argparse
import base64
import io
import json
import os
import sys
import time

import requests
from PIL import Image

SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
PROMPTS_FILE = os.path.join(SCRIPT_DIR, "prompts.json")
OUTPUT_DIR = os.path.join(SCRIPT_DIR, "output")
ASSETS_DIR = os.path.join(SCRIPT_DIR, "..", "..", "core", "assets")

CONFIG = {
    "api_url": "http://127.0.0.1:7860",
    "lora_name": "pixel_art",
    "lora_weight": 0.8,
    "sampler": "DPM++ 2M Karras",
    "steps": 28,
    "cfg_scale": 7,
    "seed": -1,
}


def load_prompts():
    with open(PROMPTS_FILE, "r", encoding="utf-8") as f:
        return json.load(f)


def check_api():
    """Verify SD WebUI is reachable."""
    url = CONFIG["api_url"]
    try:
        r = requests.get(f"{url}/sdapi/v1/options", timeout=5)
        r.raise_for_status()
        return True
    except Exception as e:
        print(f"[ERROR] Cannot reach SD WebUI at {url}")
        print(f"        {e}")
        print(f"        Make sure Forge/A1111 is running with --api flag.")
        return False


def txt2img(prompt, negative_prompt, width, height):
    """Call txt2img API and return PIL Image."""
    lora_tag = f"<lora:{CONFIG['lora_name']}:{CONFIG['lora_weight']}>"
    full_prompt = f"{lora_tag} {prompt}"

    payload = {
        "prompt": full_prompt,
        "negative_prompt": negative_prompt,
        "width": width,
        "height": height,
        "steps": CONFIG["steps"],
        "cfg_scale": CONFIG["cfg_scale"],
        "sampler_name": CONFIG["sampler"],
        "seed": CONFIG["seed"],
        "batch_size": 1,
        "n_iter": 1,
    }

    r = requests.post(f"{CONFIG['api_url']}/sdapi/v1/txt2img", json=payload, timeout=120)
    r.raise_for_status()
    data = r.json()

    img_b64 = data["images"][0]
    img_bytes = base64.b64decode(img_b64)
    return Image.open(io.BytesIO(img_bytes))


def save_image(img, output_subdir, filename):
    """Save image to both output/ and core/assets/."""
    # Save to tools/image-gen/output/
    out_path = os.path.join(OUTPUT_DIR, output_subdir, filename)
    os.makedirs(os.path.dirname(out_path), exist_ok=True)
    img.save(out_path)
    print(f"  -> {out_path}")

    # Also copy to core/assets/
    assets_path = os.path.join(ASSETS_DIR, output_subdir, filename)
    os.makedirs(os.path.dirname(assets_path), exist_ok=True)
    img.save(assets_path)
    print(f"  -> {assets_path}")


def generate_archetypes(prompts, dry_run=False):
    """Generate the 3 archetype card images."""
    print("\n=== ARCHETYPE CARDS ===\n")
    for card in prompts["archetype_cards"]:
        print(f"[{card['name'].upper()}] {card['filename']}")
        if dry_run:
            print(f"  Prompt: {card['prompt'][:80]}...")
            continue

        img = txt2img(
            prompt=card["prompt"],
            negative_prompt=card["negative_prompt"],
            width=card["width"],
            height=card["height"],
        )
        save_image(img, card["output_dir"], card["filename"])
        time.sleep(1)  # small pause between generations

    print(f"\nArchetype cards: {'would generate' if dry_run else 'done'} (3 images)")


def generate_traits(prompts, group_filter=None, dry_run=False):
    """Generate trait icons. Optionally filter to one group."""
    defaults = prompts["trait_icon_defaults"]
    base_prefix = defaults["base_prefix"]
    neg = defaults["negative_prompt"]
    w = defaults["width"]
    h = defaults["height"]

    total = 0
    for group_name, traits in prompts["trait_icons"].items():
        if group_filter and group_name != group_filter:
            continue

        palette = defaults["palettes"].get(group_name, "")
        print(f"\n=== {group_name.upper()} ({len(traits)} icons) ===\n")

        for trait in traits:
            filename = f"trait_{trait['name']}.png"
            full_prompt = f"{base_prefix}, {palette}, {trait['prompt']}"

            print(f"[{trait['name']}] {filename}")
            if dry_run:
                print(f"  Prompt: {full_prompt[:80]}...")
                continue

            img = txt2img(
                prompt=full_prompt,
                negative_prompt=neg,
                width=w,
                height=h,
            )
            save_image(img, defaults["output_dir"], filename)
            total += 1
            time.sleep(0.5)

    print(f"\nTrait icons: {'would generate' if dry_run else 'done'} ({total} images)")


def main():
    parser = argparse.ArgumentParser(description="Batch generate KidsManager game images via SD WebUI API")
    parser.add_argument("--only", choices=["archetypes", "traits"], help="Generate only archetypes or traits")
    parser.add_argument("--group", type=str, help="Generate only a specific trait group (e.g. nurturer_tier1)")
    parser.add_argument("--dry-run", action="store_true", help="Show what would be generated without calling the API")
    parser.add_argument("--url", type=str, default=CONFIG["api_url"], help=f"SD WebUI API URL (default: {CONFIG['api_url']})")
    parser.add_argument("--lora", type=str, default=CONFIG["lora_name"], help=f"LoRA filename without extension (default: {CONFIG['lora_name']})")
    parser.add_argument("--lora-weight", type=float, default=CONFIG["lora_weight"], help=f"LoRA weight (default: {CONFIG['lora_weight']})")
    parser.add_argument("--steps", type=int, default=CONFIG["steps"], help=f"Sampling steps (default: {CONFIG['steps']})")
    parser.add_argument("--seed", type=int, default=CONFIG["seed"], help=f"Seed (-1 = random, default: {CONFIG['seed']})")
    args = parser.parse_args()

    CONFIG["api_url"] = args.url
    CONFIG["lora_name"] = args.lora
    CONFIG["lora_weight"] = args.lora_weight
    CONFIG["steps"] = args.steps
    CONFIG["seed"] = args.seed

    prompts = load_prompts()

    if not args.dry_run:
        if not check_api():
            sys.exit(1)

    print(f"SD WebUI: {CONFIG['api_url']}")
    print(f"LoRA: {CONFIG['lora_name']} (weight {CONFIG['lora_weight']})")
    print(f"Steps: {CONFIG['steps']}, Seed: {CONFIG['seed']}")

    if args.only == "archetypes":
        generate_archetypes(prompts, args.dry_run)
    elif args.only == "traits":
        generate_traits(prompts, args.group, args.dry_run)
    elif args.group:
        generate_traits(prompts, args.group, args.dry_run)
    else:
        generate_archetypes(prompts, args.dry_run)
        generate_traits(prompts, None, args.dry_run)

    if not args.dry_run:
        print("\n=== ALL DONE ===")
        print(f"Images saved to: {OUTPUT_DIR}")
        print(f"Also copied to:  {ASSETS_DIR}")


if __name__ == "__main__":
    main()
