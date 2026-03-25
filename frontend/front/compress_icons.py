from PIL import Image
import os

def compress_image(image_path, output_path, size=(64, 64)):
    try:
        with Image.open(image_path) as img:
            # Resize image to a standard small size
            img = img.resize(size, Image.Resampling.LANCZOS)
            # Save with optimization
            img.save(output_path, "PNG", optimize=True)
            print(f"Compressed {image_path} -> {output_path} ({os.path.getsize(output_path)} bytes)")
    except Exception as e:
        print(f"Error compressing {image_path}: {e}")

base_dir = r"c:\Users\LQQ\Workspace\研一\论文代写\基于微信小程序的自助书店借阅管理系统设计与实现\代码\frontend\front\src\static\tabbar"
icons = ["home.png", "home-active.png", "user.png", "user-active.png"]

for icon in icons:
    path = os.path.join(base_dir, icon)
    if os.path.exists(path):
        compress_image(path, path)
    else:
        print(f"File not found: {path}")
