from PIL import Image
from collections import Counter

def get_dominant_colors(image_path, num_colors=3):
    try:
        image = Image.open(image_path)
        image = image.convert('RGB')
        image = image.resize((50, 50)) # Resize for speed
        pixels = list(image.getdata())
        counts = Counter(pixels)
        dominant = counts.most_common(num_colors)
        return ['#{:02x}{:02x}{:02x}'.format(r, g, b) for (r, g, b), count in dominant]
    except Exception as e:
        print(f"Error: {e}")
        return []

colors = get_dominant_colors('icon.png')
print("DOMINANT_COLORS:", colors)
