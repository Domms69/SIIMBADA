import re

filepath = 'src/main/resources/static/pages/laporan.html'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# Pattern to remove the date-picker in laporan.html
pattern = r'<div class="date-picker">\s*<i data-lucide="calendar"></i>\s*01/01/2026.*?<i data-lucide="calendar"></i>\s*</div>'
content = re.sub(pattern, '', content, flags=re.DOTALL)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print("Done patching laporan.html")
