import re

filepath = 'src/main/resources/static/pages/stok.html'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# Remove the date-picker-simulate block
pattern = r'<div class="date-picker-simulate">.*?</div>'
content = re.sub(pattern, '', content, flags=re.DOTALL)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print("Done patching stok.html")
