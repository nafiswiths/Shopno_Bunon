import os
from PIL import Image

img_dir = "src/main/resources/static/img"

mappings = {
    "Macrame Jute Bag by Maison Bengal– La Garçonne.jpg": "jute_bag.webp",
    "Nakshi design.jpg": "nakshi_design.webp",
    "Nokshi Kantha Tapestry_ Bangladeshi Quilted Silk Art.jpg": "nakshi_tapestry.webp",
    "bg.png": "bg.webp",
    "download.jpg": "bamboo_craft.webp",
    "register-bg.png": "register_bg.webp"
}

for src_name, dest_name in mappings.items():
    src_path = os.path.join(img_dir, src_name)
    dest_path = os.path.join(img_dir, dest_name)
    
    if os.path.exists(src_path):
        print(f"Optimizing {src_name} -> {dest_name}")
        try:
            with Image.open(src_path) as img:
                # Handle alpha channel transparent images (like png with transparent bg)
                if img.mode in ('RGBA', 'LA') and dest_name != "bg.webp":
                    background = Image.new('RGB', img.size, (255, 255, 255))
                    background.paste(img, mask=img.split()[3])
                    img = background
                elif img.mode != 'RGB':
                    img = img.convert('RGB')
                
                # Resize extremely large images
                max_size = 1600
                if img.width > max_size:
                    ratio = max_size / img.width
                    new_size = (max_size, int(img.height * ratio))
                    img = img.resize(new_size, Image.Resampling.LANCZOS)
                
                # Save as WebP
                img.save(dest_path, "WEBP", quality=82)
                size_kb = os.path.getsize(dest_path) / 1024
                print(f"Successfully saved {dest_name} ({size_kb:.1f} KB)")
        except Exception as e:
            print(f"Failed to optimize {src_name}: {e}")
    else:
        print(f"Source file {src_name} does not exist at {src_path}")
