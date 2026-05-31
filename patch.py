import re
import os

filepath = 'src/main/resources/static/pages/kelompok-tani.html'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

new_css = """        /* Summary Section - Modern Clean */
        .summary-section {
            background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
            border-radius: 20px;
            border: 1px solid rgba(226, 232, 240, 0.8);
            padding: 35px;
            display: flex;
            gap: 40px;
            align-items: stretch;
            margin-bottom: 25px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.03);
            position: relative;
            overflow: hidden;
        }
        
        .summary-section::before {
            content: '';
            position: absolute;
            top: 0; left: 0; width: 100%; height: 4px;
            background: linear-gradient(90deg, #108e45, #4ade80);
        }

        .summary-left {
            flex: 1.4;
            display: flex;
            flex-direction: column;
            z-index: 1;
        }

        .summary-right {
            flex: 1;
            display: flex;
            flex-direction: column;
            z-index: 1;
        }

        .summary-header {
            display: flex;
            align-items: center;
            gap: 20px;
            margin-bottom: 30px;
        }

        .summary-icon {
            width: 60px;
            height: 60px;
            background: linear-gradient(135deg, #108e45 0%, #064e27 100%);
            border-radius: 16px;
            display: flex;
            align-items: center;
            justify-content: center;
            color: white;
            box-shadow: 0 8px 15px rgba(16, 142, 69, 0.2);
            transform: rotate(-5deg);
        }
        
        .summary-icon svg {
            width: 28px;
            height: 28px;
            transform: rotate(5deg);
        }

        .summary-title h3 {
            font-size: 1.5rem;
            font-weight: 800;
            color: #0f172a;
            margin-bottom: 6px;
            letter-spacing: -0.5px;
        }

        .summary-title p {
            font-size: 0.95rem;
            color: #64748b;
            font-weight: 500;
        }

        .stat-boxes {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 20px;
            margin-top: auto;
        }

        .stat-box {
            border: 1px solid #f1f5f9;
            border-radius: 16px;
            padding: 20px;
            background: white;
            box-shadow: 0 4px 6px rgba(0,0,0,0.01);
            transition: transform 0.2s, box-shadow 0.2s;
        }
        
        .stat-box:hover {
            transform: translateY(-3px);
            box-shadow: 0 8px 15px rgba(0,0,0,0.03);
            border-color: #e2e8f0;
        }

        .stat-box-label {
            font-size: 0.8rem;
            color: #64748b;
            font-weight: 600;
            display: flex;
            align-items: center;
            gap: 8px;
            margin-bottom: 12px;
            text-transform: uppercase;
            letter-spacing: 0.5px;
        }

        .stat-box-label svg {
            width: 16px;
            height: 16px;
        }

        .stat-box-value {
            font-size: 1.8rem;
            font-weight: 800;
            color: #0f172a;
        }

        .summary-title-small {
            font-size: 1rem;
            font-weight: 700;
            color: #0f172a;
            margin-bottom: 15px;
            display: flex;
            align-items: center;
            gap: 8px;
        }

        /* Map Container */
        .map-container {
            flex: 1;
            border-radius: 16px;
            border: 1px solid #e2e8f0;
            overflow: hidden;
            box-shadow: 0 4px 15px rgba(0,0,0,0.03);
            min-height: 220px;
            z-index: 1;
            background: #e2e8f0;
        }
        
        /* Custom map marker style */
        .custom-map-marker {
            background: #108e45;
            color: white;
            border: 2px solid white;
            border-radius: 50%;
            text-align: center;
            font-weight: bold;
            font-size: 12px;
            line-height: 24px;
            box-shadow: 0 2px 5px rgba(0,0,0,0.3);
        }
    </style>
</head>
<body>

    <div class="dashboard-layout">
        <!-- Sidebar -->
        <aside class="sidebar">
            <div class="sidebar-brand">
                <svg viewBox="0 0 100 100" fill="none" xmlns="http://www.w3.org/2000/svg">"""

content = re.sub(r'/\* Summary Section \*/.*?(<svg viewBox="0 0 100 100" fill="none" xmlns="http://www.w3.org/2000/svg">)', new_css, content, flags=re.DOTALL)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
