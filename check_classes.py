import os
import re

files = ['dashboard.html', 'pages/petani.html', 'pages/kelompok-tani.html', 'pages/komoditas.html', 'pages/stok.html']
for f in files:
    try:
        content = open('src/main/resources/static/'+f, encoding='utf-8').read()
        print(f'--- {f} ---')
        classes = set(re.findall(r'class=\"([^\"]+)\"', content))
        for c in classes:
            # Check if this class has a white background in the original file
            if 'background: white' in content or 'background-color: white' in content or 'background:#fff' in content:
                pass # Just look at the classes for now
            if any(word in c for word in ['card', 'table', 'wrapper', 'container', 'box', 'footer', 'panel', 'content']):
                print(c)
    except Exception as e:
        print(e)
