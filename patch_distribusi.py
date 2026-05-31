import re

filepath = 'src/main/resources/static/pages/distribusi.html'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# Fix main-wrapper
content = content.replace(
'''        /* Main Content Wrapper */
        .main-wrapper {
            flex: 1;
            display: flex;
            flex-direction: column;
            min-width: 0;
        }''',
'''        /* Main Content Wrapper */
        .main-wrapper {
            flex: 1;
            display: flex;
            flex-direction: column;
            min-width: 0;
            overflow: hidden;
        }'''
)

# Fix content-area
content = content.replace(
'''        /* Content Area */
        .content-area {
            flex: 1;
            padding: 30px 40px;
            overflow-y: auto;
            display: flex;
            flex-direction: column;
        }''',
'''        /* Content Area */
        .content-area {
            flex: 1;
            padding: 30px 40px;
            overflow-y: auto;
            display: block;
            height: 100%;
            min-height: 0;
        }'''
)

# Fix table-card
content = content.replace(
'''        /* Timeline Table Card */
        .table-card {
            background: white;
            border-radius: 16px;
            border: 1px solid #e2e8f0;
            padding: 0;
            display: flex;
            flex-direction: column;
            overflow: hidden;
            margin-bottom: 30px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.01);
        }''',
'''        /* Timeline Table Card */
        .table-card {
            background: white;
            border-radius: 16px;
            border: 1px solid #e2e8f0;
            padding: 0;
            display: flex;
            flex-direction: column;
            overflow-x: auto;
            overflow-y: hidden;
            margin-bottom: 30px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.01);
        }'''
)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print("Done patching distribusi.html")
