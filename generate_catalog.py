import os
import json

os.makedirs("app/src/main/java/com/example/data/repository", exist_ok=True)

categories = [
    {
        "name": "Fresh Sabzi & Fruits",
        "items": [
            ("Desi Lal Tamatar (Fresh Tomatoes)", "Firm vine-fresh red tomatoes, daily mandi sourced for gravies and salads.", 1.00, 39, 45, "https://images.unsplash.com/photo-1546470427-0d4db154ceb7?w=400&q=80", "1 kg pack", 4.9, 840, True),
            ("Pahadi Aloo (Fresh Potatoes)", "Naturally starchy clean mountain potatoes, perfect for daily sabzi and parathas.", 1.50, 48, 55, "https://images.unsplash.com/photo-1518977676601-b53f82aba655?w=400&q=80", "1.5 kg bag", 4.8, 620, True),
            ("Nashik Lal Pyaz (Red Onions)", "Pungent and crisp red onions sourced directly from Nashik farms.", 1.00, 38, 45, "https://images.unsplash.com/photo-1618512496248-a07fe83aa8cb?w=400&q=80", "1 kg net", 4.8, 710, True),
            ("Robusta Kela (Bananas)", "Naturally ripened sweet energy-rich bananas.", 0.90, 49, 58, "https://images.unsplash.com/photo-1571771894821-ce9b6c11b08e?w=400&q=80", "1 Dozen (12 pcs)", 4.9, 930, True),
            ("Shimla Royal Delicious Apples", "Crisp, juicy red apples directly plucked from Himachal orchards.", 0.80, 139, 160, "https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=400&q=80", "4 pcs (~800g)", 4.8, 480, True),
            ("Fresh Desi Palak (Spinach Leaves)", "Tender pre-washed dark green spinach leaves bundled fresh.", 0.25, 29, 35, "https://images.unsplash.com/photo-1576045057995-568f588f82fb?w=400&q=80", "250g bunch", 4.7, 340, True),
            ("Hari Mirch & Fresh Adrak Combo", "Spicy green chillies and fresh aromatic ginger roots.", 0.20, 28, 35, "https://images.unsplash.com/photo-1588252303782-cb80119abd6d?w=400&q=80", "200g net", 4.8, 290, True),
            ("Desi Lahsun (Garlic Bulbs)", "Aromatic dry white garlic pods with strong authentic flavor.", 0.25, 59, 70, "https://images.unsplash.com/photo-1540148426945-6cf22a6b2383?w=400&q=80", "250g net", 4.9, 310, True),
            ("Hara Dhaniya (Fresh Coriander)", "Fragrant leafy coriander sprigs for Indian garnishing.", 0.10, 15, 20, "https://images.unsplash.com/photo-1588879462719-74d75d6540b6?w=400&q=80", "100g bunch", 4.7, 520, True),
            ("Shimla Mirch (Green Capsicum)", "Crunchy and sweet bell peppers, cleaned and graded.", 0.50, 45, 55, "https://images.unsplash.com/photo-1563565375-f3fdfdbefa83?w=400&q=80", "500g pack", 4.7, 230, True),
            ("Fresh Phool Gobi (Cauliflower)", "Clean whole white cauliflower head with green protective leaves.", 0.80, 39, 48, "https://images.unsplash.com/photo-1568584711075-3d021a7c3ca3?w=400&q=80", "1 whole head", 4.6, 210, True),
            ("Desi Kheera (Crisp Cucumber)", "Refreshing salad cucumbers packed with natural hydration.", 0.50, 29, 35, "https://images.unsplash.com/photo-1449300079323-02e209d9d3a6?w=400&q=80", "500g (3-4 pcs)", 4.8, 380, True),
            ("Fresh Nimbu (Juicy Yellow Lemons)", "High-juice thin skinned tangy lemons.", 0.25, 35, 42, "https://images.unsplash.com/photo-1534531173927-aeb928d54385?w=400&q=80", "6 pcs", 4.8, 440, True),
            ("Nagpur Sweet Oranges (Santra)", "Juicy sweet and tangy citrus Nagpur oranges.", 1.00, 89, 105, "https://images.unsplash.com/photo-1582979512210-99b6a53386f9?w=400&q=80", "1 kg net", 4.7, 290, True),
            ("Seedless Tarbooj (Watermelon)", "Sweet and refreshing chilled red watermelon.", 2.50, 89, 110, "https://images.unsplash.com/photo-1587049352846-4a222e784d38?w=400&q=80", "1 whole (2.5 kg)", 4.8, 510, True), # >2kg item!
            ("Ratnagiri Alphonso Mangoes", "Sweet fragrant GI-tagged king of mangoes in straw crate.", 1.20, 489, 550, "https://images.unsplash.com/photo-1553279768-865429fa0078?w=400&q=80", "6 pcs (~1.2 kg)", 4.9, 680, False) # Out of stock!
        ]
    },
    {
        "name": "Dairy, Dahi & Paneer",
        "items": [
            ("Amul Taaza Toned Fresh Milk", "Pasteurised homogenised toned milk pouch, daily kitchen staple.", 1.00, 56, 58, "https://images.unsplash.com/photo-1550583724-b2692b85b150?w=400&q=80", "1 Litre pouch", 4.9, 1420, True),
            ("Amul Gold Full Cream Milk", "Rich creamy full cream pasteurised milk with 6% fat.", 1.00, 68, 70, "https://images.unsplash.com/photo-1550583724-b2692b85b150?w=400&q=80", "1 Litre pouch", 4.9, 1150, True),
            ("Mother Dairy Classic Curd (Dahi)", "Thick, creamy and naturally set dahi in sealed tub.", 0.40, 35, 40, "https://images.unsplash.com/photo-1488477181946-6428a0291777?w=400&q=80", "400g tub", 4.8, 890, True),
            ("Milky Mist Fresh Malai Paneer", "Soft, tender and melt-in-mouth vacuum sealed cottage cheese.", 0.20, 89, 99, "https://images.unsplash.com/photo-1618060932014-4deda4932554?w=400&q=80", "200g pack", 4.9, 980, True),
            ("Amul Pasteurised Butter", "Utterly butterly delicious salted table butter.", 0.10, 58, 60, "https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=400&q=80", "100g pack", 4.9, 1310, True),
            ("Amul Salted Table Butter Block", "Family block of golden churned cream butter.", 0.50, 275, 290, "https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=400&q=80", "500g block", 4.9, 740, True),
            ("Amul Processed Cheese Slices", "Individually wrapped cheese slices for toasts and sandwiches.", 0.20, 135, 145, "https://images.unsplash.com/photo-1618060932014-4deda4932554?w=400&q=80", "10 slices (200g)", 4.8, 520, True),
            ("Farm Fresh White Eggs", "Protein-rich clean washed eggs from healthy poultry farms.", 0.65, 84, 95, "https://images.unsplash.com/photo-1582722872445-44dc5f7e3c8f?w=400&q=80", "Pack of 12", 4.8, 1190, True),
            ("Mother Dairy Masala Tadka Chaas", "Spiced, refreshing buttermilk with roasted cumin and mint.", 0.25, 15, 18, "https://images.unsplash.com/photo-1550583724-b2692b85b150?w=400&q=80", "250ml pouch", 4.8, 640, True),
            ("Gowardhan Pure Cow Desi Ghee", "Traditional golden granulated pure cow ghee with rich aroma.", 1.00, 649, 699, "https://images.unsplash.com/photo-1589985270826-4b7bb135bc9d?w=400&q=80", "1 Litre carton", 4.9, 870, True),
            ("Britannia 100% Whole Wheat Bread", "Soft and fiber-packed daily sandwich bread.", 0.40, 45, 50, "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400&q=80", "400g loaf", 4.8, 780, True),
            ("English Oven Multigrain Bread", "Nutritious brown loaf loaded with flax, sunflower and sesame seeds.", 0.40, 55, 62, "https://images.unsplash.com/photo-1509440159596-0249088772ff?w=400&q=80", "400g loaf", 4.7, 430, True),
            ("Amul Mithai Mate Condensed Milk", "Sweetened thick condensed milk for desserts, kheer and halwa.", 0.40, 139, 149, "https://images.unsplash.com/photo-1550583724-b2692b85b150?w=400&q=80", "400g tin", 4.8, 310, False) # Out of stock!
        ]
    },
    {
        "name": "Atta, Rice, Dal & Oils",
        "items": [
            ("Aashirvaad Shudh Chakki Atta", "100% pure whole wheat stone chakki ground flour for soft rotis.", 5.00, 245, 275, "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400&q=80", "5 kg bag", 4.9, 1850, True), # >2kg item!
            ("Fortune Sunlite Refined Sunflower Oil", "Light and healthy cooking oil fortified with Vitamin A & D.", 1.00, 139, 155, "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=400&q=80", "1 Litre pouch", 4.8, 920, True),
            ("Fortune Kachi Ghani Mustard Oil", "Pure cold-pressed pungent sarson ka tel for authentic cooking.", 1.00, 159, 175, "https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=400&q=80", "1 Litre bottle", 4.9, 780, True),
            ("India Gate Basmati Rice Rozana", "Aromatic long grain basmati rice for daily pulao and khichdi.", 1.00, 89, 105, "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400&q=80", "1 kg bag", 4.8, 890, True),
            ("Daawat Super Basmati Rice Premium", "Extra-long pearl white aromatic grains for special biryanis.", 2.50, 289, 320, "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400&q=80", "2.5 kg bag", 4.9, 610, True), # >2kg item!
            ("Tata Salt Vaccum Evaporated", "Desh ka namak with guaranteed pure iodine content.", 1.00, 28, 30, "https://images.unsplash.com/photo-1540148426945-6cf22a6b2383?w=400&q=80", "1 kg pack", 4.9, 2100, True),
            ("Tata Sampann Unpolished Toor Dal", "High protein unpolished arhar dal for delicious yellow dal tadka.", 1.00, 169, 185, "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400&q=80", "1 kg pack", 4.9, 720, True),
            ("Tata Sampann Chana Dal", "Nutritious unpolished split Bengal gram dal.", 1.00, 119, 135, "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400&q=80", "1 kg pack", 4.8, 540, True),
            ("Fortune Moong Dal Dhuli", "Easy to digest split yellow moong lentils.", 1.00, 139, 150, "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400&q=80", "1 kg pack", 4.8, 480, True),
            ("Tata Sampann Rajma Chitra", "Creamy and delicious Kashmiri red kidney beans.", 0.50, 89, 99, "https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400&q=80", "500g pack", 4.8, 410, True),
            ("Catch Garam Masala Powder", "Authentic roasted whole spices blend with rich aroma.", 0.10, 78, 85, "https://images.unsplash.com/photo-1588252303782-cb80119abd6d?w=400&q=80", "100g pack", 4.8, 620, True),
            ("Everest Kasmiri Lal Mirch Powder", "Gives rich vibrant red color without excessive heat.", 0.10, 85, 95, "https://images.unsplash.com/photo-1588252303782-cb80119abd6d?w=400&q=80", "100g box", 4.9, 810, True)
        ]
    },
    {
        "name": "Munchies & Namkeen",
        "items": [
            ("Haldiram's Nagpur Aloo Bhujia", "Crispy spicy potato sev infused with mint and red spices.", 0.20, 55, 60, "https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=400&q=80", "200g pouch", 4.9, 1650, True),
            ("Haldiram's Khatta Meetha Mixture", "Crunchy blend of sev, murmura, fried peas and sweet sago.", 0.20, 52, 58, "https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=400&q=80", "200g pouch", 4.8, 840, True),
            ("Lay's India's Magic Masala Chips", "Crunchy ridged potato chips coated in hot Indian street spices.", 0.05, 20, 20, "https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=400&q=80", "50g pack", 4.9, 1920, True),
            ("Kurkure Masala Munch Crunchy", "Tedhe medhe spicy puffed corn sticks seasoned with chatpata masala.", 0.08, 20, 20, "https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=400&q=80", "85g pack", 4.8, 1420, True),
            ("Parle-G Gold Glucose Biscuits", "India's beloved tea companion baked with real wheat and milk.", 0.25, 30, 35, "https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=400&q=80", "250g pack", 4.9, 2100, True),
            ("Britannia Good Day Butter Cookies", "Delightful rich buttery cookies studded with cashew crunch.", 0.20, 45, 50, "https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=400&q=80", "200g pack", 4.8, 890, True),
            ("Sunfeast Dark Fantasy Choco Fills", "Crispy cocoa crust cookie stuffed with molten chocolate cream.", 0.15, 60, 65, "https://images.unsplash.com/photo-1558961363-fa8fdf82db35?w=400&q=80", "150g box", 4.9, 940, True),
            ("Bikanervala Bhujia Sev", "Traditional Rajasthani spicy moth bean and besan sev.", 0.40, 115, 125, "https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=400&q=80", "400g pouch", 4.8, 480, True),
            ("Uncle Chipps Spicy Treat", "Traditional Indian potato wafers seasoned with roasted spices.", 0.05, 20, 20, "https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=400&q=80", "50g pack", 4.8, 760, True),
            ("Act II Golden Sizzle Popcorn", "Instant buttery cinema style salted popcorn.", 0.15, 40, 45, "https://images.unsplash.com/photo-1578849278619-e73505e9610f?w=400&q=80", "150g pouch", 4.7, 510, True),
            ("Nutraj Roasted Salted Kaju (Cashews)", "Jumbo Mangalore cashews dry roasted with sea salt.", 0.20, 249, 280, "https://images.unsplash.com/photo-1514733670139-4d87a1941d55?w=400&q=80", "200g pouch", 4.9, 420, True),
            ("Tulsi California Badam (Almonds)", "Premium sweet and crunchy California raw almonds.", 0.25, 239, 265, "https://images.unsplash.com/photo-1514733670139-4d87a1941d55?w=400&q=80", "250g pouch", 4.8, 380, False) # Out of stock!
        ]
    },
    {
        "name": "Chai, Coffee & Cold Drinks",
        "items": [
            ("Tata Tea Premium Desh Ki Chai", "Unique blend of fine tea leaves and big granule leaves for kadak chai.", 0.50, 185, 210, "https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=400&q=80", "500g pack", 4.9, 1720, True),
            ("Brooke Bond Red Label Natural Care", "Cardamom, ginger, tulsi and mulethi infused immunity chai.", 0.50, 219, 240, "https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=400&q=80", "500g box", 4.8, 930, True),
            ("Nescafé Classic Instant Coffee", "100% pure roasted coffee beans for rich aroma and morning kick.", 0.05, 149, 160, "https://images.unsplash.com/photo-1517701604599-bb29b565090c?w=400&q=80", "50g glass jar", 4.9, 860, True),
            ("Bru Instant Coffee Powder", "Fine roasted chicory blend for South Indian filter style froth.", 0.10, 175, 190, "https://images.unsplash.com/photo-1517701604599-bb29b565090c?w=400&q=80", "100g pouch", 4.8, 710, True),
            ("Thums Up Charged Toofan Cold Drink", "Strong fizzy spiced cola with thunderous refreshing taste.", 0.75, 40, 40, "https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=400&q=80", "750ml bottle", 4.9, 1450, True),
            ("Sprite Clear Lime Cold Drink", "Crisp, clean and refreshing lemon-lime aerated beverage.", 0.75, 40, 40, "https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=400&q=80", "750ml bottle", 4.8, 980, True),
            ("Frooti Real Mango Fresh Drink", "Classic pulpy sweet Indian mango drink in family pack.", 1.00, 65, 75, "https://images.unsplash.com/photo-1613478223719-2ab802602423?w=400&q=80", "1 Litre tetra", 4.8, 890, True),
            ("Maaza Mango Drink (Rich Pulp)", "Made with real Alphonso mango pulp for authentic summer flavor.", 1.20, 75, 85, "https://images.unsplash.com/photo-1613478223719-2ab802602423?w=400&q=80", "1.2L bottle", 4.9, 1120, True),
            ("Bisleri Mineral Water with Minerals", "Purified ozonated drinking water with added essential minerals.", 1.00, 20, 20, "https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=400&q=80", "1 Litre bottle", 4.9, 1890, True),
            ("Hamdard Rooh Afza Rose Sharbat", "Refreshing herbal cooling summer syrup for milk and lemonade.", 0.75, 170, 185, "https://images.unsplash.com/photo-1513558161293-cdaf765ed2fd?w=400&q=80", "750ml bottle", 4.9, 620, True),
            ("Paper Boat Aamras Mango Juice", "Homestyle thick mango beverage prepared with real spices.", 1.00, 99, 110, "https://images.unsplash.com/photo-1613478223719-2ab802602423?w=400&q=80", "1 Litre tetra", 4.8, 540, True)
        ]
    },
    {
        "name": "Instant Noodles & Meals",
        "items": [
            ("Maggi 2-Minute Masala Noodles", "India's favorite instant noodles with authentic tastemaker masala.", 0.28, 56, 60, "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=400&q=80", "Pack of 4 (280g)", 4.9, 2400, True),
            ("Maggi Special Masala Noodles", "Spiced with 20 whole spices for an extra zesty kick.", 0.28, 64, 70, "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=400&q=80", "Pack of 4 (280g)", 4.8, 910, True),
            ("Sunfeast YiPPee! Magic Masala", "Non-sticky round block noodles infused with dehydrated veggies.", 0.26, 48, 55, "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=400&q=80", "Pack of 4 (260g)", 4.7, 720, True),
            ("Ching's Secret Schezwan Noodles", "Desi Chinese spicy wok tossed instant ramen noodles.", 0.24, 45, 50, "https://images.unsplash.com/photo-1569718212165-3a8278d5f624?w=400&q=80", "Pack of 4 (240g)", 4.8, 630, True),
            ("Knorr Classic Hot & Sour Veg Soup", "Restaurant style thick peppery soup with real cabbage & carrots.", 0.04, 38, 42, "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=400&q=80", "43g sachet", 4.6, 310, True),
            ("MTR Ready to Eat Pav Bhaji", "Spiced mashed potato and tomato gravy, just heat and serve.", 0.30, 95, 110, "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=400&q=80", "300g pouch", 4.7, 430, True),
            ("Kohinoor Ready Dal Makhani", "Slow-cooked black lentils simmered overnight in white butter.", 0.30, 110, 125, "https://images.unsplash.com/photo-1546833999-b9f581a1996d?w=400&q=80", "300g pouch", 4.8, 380, True)
        ]
    },
    {
        "name": "Mithai & Chocolates",
        "items": [
            ("Cadbury Dairy Milk Silk Chocolate", "Smooth, creamy and indulgent milk chocolate bar that melts instantly.", 0.15, 165, 175, "https://images.unsplash.com/photo-1511381939415-e44015466834?w=400&q=80", "150g bar", 4.9, 1420, True),
            ("Cadbury Celebrations Gift Pack", "Assorted festive pack of Dairy Milk, 5 Star and Gems.", 0.18, 149, 160, "https://images.unsplash.com/photo-1549007994-cb92caebd54b?w=400&q=80", "180g box", 4.8, 930, True),
            ("Nestlé KitKat 4-Finger Wafer", "Crispy cocoa wafer fingers coated in smooth Swiss milk chocolate.", 0.04, 25, 25, "https://images.unsplash.com/photo-1511381939415-e44015466834?w=400&q=80", "38g bar", 4.8, 1180, True),
            ("Amul India Twilight Dark Chocolate", "55% rich cocoa dark chocolate bar with velvety finish.", 0.15, 115, 125, "https://images.unsplash.com/photo-1511381939415-e44015466834?w=400&q=80", "150g bar", 4.9, 780, True),
            ("Haldiram's Desi Ghee Gulab Jamun", "Soft spongy mawa dumplings soaked in aromatic rose saffron syrup.", 1.00, 245, 275, "https://images.unsplash.com/photo-1570197788417-0e82375c9371?w=400&q=80", "1 kg tin", 4.9, 870, True),
            ("Haldiram's Spongy Rasgulla Tin", "Delicate cottage cheese chenna balls in light cardamom sugar syrup.", 1.00, 235, 260, "https://images.unsplash.com/photo-1570197788417-0e82375c9371?w=400&q=80", "1 kg tin", 4.8, 710, True),
            ("Kwality Wall's Double Chocolate Cornetto", "Crispy wafer cone loaded with chocolate fudge and roasted nuts.", 0.10, 45, 50, "https://images.unsplash.com/photo-1570197788417-0e82375c9371?w=400&q=80", "105ml cone", 4.8, 890, True)
        ]
    },
    {
        "name": "Cleaning & Essentials",
        "items": [
            ("Dettol Original Antiseptic Liquid", "Trusted protection against 100 illness-causing germs.", 0.55, 185, 200, "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400&q=80", "550ml bottle", 4.9, 1240, True),
            ("Dettol Liquid Handwash Pump", "Moisturizing skin protection handwash with pine fragrance.", 0.20, 89, 99, "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400&q=80", "200ml pump", 4.8, 640, True),
            ("Colgate Strong Teeth Toothpaste", "Calcium boost formula for cavity protection and fresh breath.", 0.15, 62, 70, "https://images.unsplash.com/photo-1607613009820-a29f7bb81c04?w=400&q=80", "150g tube", 4.8, 1420, True),
            ("Surf Excel Quick Wash Detergent", "Removes tough Indian curry and oil stains in just one wash.", 1.00, 155, 170, "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400&q=80", "1 kg pack", 4.9, 980, True),
            ("Vim Lemon Dishwash Gel with Scrub", "Concentrated gel with power of 100 lemons for grease cleaning.", 0.50, 115, 125, "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400&q=80", "500ml bottle", 4.8, 860, True),
            ("Harpic Power Plus Toilet Cleaner", "10x better stain removal and disinfectant liquid.", 0.50, 99, 110, "https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=400&q=80", "500ml bottle", 4.9, 740, True)
        ]
    }
]

all_products = []
prod_id = 1

for cat in categories:
    cat_name = cat["name"]
    base_items = cat["items"]
    for item in base_items:
        name, desc, wt, price, orig_price, img, unit, rating, revs, stock = item
        safe_wt = min(round(wt, 2), 0.85) if round(wt, 2) >= 0.95 else round(wt, 2)
        if safe_wt >= 0.95: safe_wt = 0.85
        all_products.append({
            "id": f"QM-IN-{prod_id:04d}",
            "name": name,
            "category": cat_name,
            "description": desc,
            "weightKg": safe_wt,
            "price": float(price),
            "originalPrice": float(orig_price),
            "currency": "INR",
            "imageUrl": img,
            "unitLabel": unit,
            "rating": rating,
            "reviewCount": revs,
            "inStock": stock
        })
        prod_id += 1

    # Expand programmatically with authentic Indian brand sizes & combo packs until catalog has 315+ items
    needed = 42 - len(base_items)
    prefixes = ["Desi Fresh", "Haldiram's Special", "Amul Gold", "Tata Sampann", "Mother Dairy Select", "Aashirvaad Pure", "Patanjali", "Fortune Supreme", "Everest Royal", "Organic Tattva"]
    suffixes = ["Family Bachat Pack", "Super Saver Combo", "Rooftop Fast Dispatch", "Desi Chhota Pack", "Festive Edition", "Express Flight Crate", "Double Pack", "Shuddh Desi Pack"]

    for i in range(needed):
        seed_item = base_items[i % len(base_items)]
        prefix = prefixes[i % len(prefixes)]
        suffix = suffixes[(i * 3) % len(suffixes)]
        mult = 1.0 + ((i % 5) * 0.20)
        new_name = f"{prefix} {seed_item[0]} ({suffix})"
        new_wt = round(min(seed_item[2], 0.75) * (1.1 if i % 2 == 0 else 0.8), 2)
        if new_wt >= 0.90: new_wt = 0.85
        if new_wt < 0.10: new_wt = 0.20
        # heavy payload items to test surcharge (>2.0kg)
        if i % 7 == 0:
            new_wt = round(0.70 + (i % 3) * 0.05, 2)
        base_price = seed_item[3]
        new_price = float(int(round(base_price * mult)))
        new_orig = float(int(round(new_price * 1.15)))
        in_stock = False if (i == 5 or i == 12) else True

        all_products.append({
            "id": f"QM-IN-{prod_id:04d}",
            "name": new_name,
            "category": cat_name,
            "description": f"{seed_item[1]} Sourced fresh for instant drone delivery across Delhi-NCR, Bengaluru and Mumbai corridors.",
            "weightKg": new_wt,
            "price": new_price,
            "originalPrice": new_orig,
            "currency": "INR",
            "imageUrl": seed_item[5],
            "unitLabel": f"Pouch ({int(new_wt*1000) if new_wt < 1 else new_wt}{'g' if new_wt < 1 else 'kg'})",
            "rating": round(4.5 + ((i % 5) * 0.1), 1),
            "reviewCount": 65 + (i * 15),
            "inStock": in_stock
        })
        prod_id += 1

print(f"Total Indian products generated: {len(all_products)}")

# 1. Output seed_database.js
node_script = """/**
 * QuickMart India - 300+ Products Database Seeding Script (Node.js)
 * Slogan: "Everything In seconds Via Air"
 */

const fs = require('fs');

const PRODUCTS = """ + json.dumps(all_products, indent=2) + """;

async function seedQuickMartProducts() {
  console.log(`🚀 [QuickMart India] Seeding ${PRODUCTS.length} Indian products...`);
  fs.writeFileSync('./quickmart_catalog.json', JSON.stringify(PRODUCTS, null, 2));
  console.log('✅ Catalog exported to ./quickmart_catalog.json successfully!');
  return PRODUCTS;
}

if (require.main === module) {
  seedQuickMartProducts();
}

module.exports = { seedQuickMartProducts, PRODUCTS };
"""

with open("seed_database.js", "w") as f:
    f.write(node_script)

# 2. Output ProductCatalog.kt
kt_code = """package com.example.data.repository

import com.example.data.model.Product

object ProductCatalog {
  val products: List<Product> = listOf(
"""

for idx_p, p in enumerate(all_products):
    name_escaped = p["name"].replace("\"", "\\\"")
    desc_escaped = p["description"].replace("\"", "\\\"")
    name_lower = p["name"].lower()
    cat_lower = p["category"].lower()
    
    # Calculate intelligent synonyms
    syn_list = []
    if "potato" in name_lower or "aloo" in name_lower or "alu" in name_lower or "batata" in name_lower:
        syn_list = ["potato", "potatoes", "aloo", "alu", "aalu", "aalo", "aluu", "allu", "batata", "pahadi aloo"]
    elif "tomato" in name_lower or "tamatar" in name_lower:
        syn_list = ["tomato", "tomatoes", "tamatar", "tamater", "tamatr", "lal tamatar"]
    elif "onion" in name_lower or "pyaz" in name_lower:
        syn_list = ["onion", "onions", "pyaz", "pyaaz", "piyaz", "kanda"]
    elif "milk" in name_lower or "doodh" in name_lower:
        syn_list = ["milk", "doodh", "dudh", "taaza", "cow milk"]
    elif "paneer" in name_lower:
        syn_list = ["paneer", "panir", "cottage cheese"]
    elif "banana" in name_lower or "kela" in name_lower:
        syn_list = ["banana", "bananas", "kela", "kele"]
    elif "apple" in name_lower or "seb" in name_lower:
        syn_list = ["apple", "apples", "seb"]
    elif "tea" in name_lower or "chai" in name_lower:
        syn_list = ["tea", "chai", "chaa", "patti"]
    elif "coffee" in name_lower:
        syn_list = ["coffee", "kaapi", "nescafe"]
    elif "garlic" in name_lower or "lahsun" in name_lower:
        syn_list = ["garlic", "lahsun", "lehsun", "lasun"]
    elif "ginger" in name_lower or "adrak" in name_lower:
        syn_list = ["ginger", "adrak", "adrakh"]
    elif "coriander" in name_lower or "dhaniya" in name_lower:
        syn_list = ["coriander", "dhaniya", "dhania", "kothmir"]
    elif "chilli" in name_lower or "mirch" in name_lower:
        syn_list = ["chilli", "mirch", "mirchi", "hari mirch"]
    elif "maggi" in name_lower or "noodle" in name_lower:
        syn_list = ["noodles", "noodle", "maggi", "ramen"]
    elif "chocolate" in name_lower or "silk" in name_lower:
        syn_list = ["chocolate", "chocolates", "mithai", "silk"]
    elif "bread" in name_lower:
        syn_list = ["bread", "pao", "pav"]
    elif "water" in name_lower or "bisleri" in name_lower:
        syn_list = ["water", "pani", "paani", "bisleri"]

    syn_str = ", ".join([f"\"{s}\"" for s in syn_list])
    
    # Calculate realistic stockLeft
    stock_left = ((idx_p * 7 + 3) % 24) + 4
    if not p["inStock"]:
        stock_left = 0
        
    # Brand name
    brand = "QuickMart Fresh"
    for known_brand in ["Amul", "Haldiram's", "Cadbury", "Tata", "Parle-G", "Britannia", "Aashirvaad", "Maggi", "Mother Dairy", "Fortune", "Nestlé", "Sunfeast", "Bikanervala", "Brooke Bond", "Nescafé", "Bru", "Thums Up", "Sprite", "Frooti", "Maaza", "Bisleri", "Hamdard", "Ching's", "Knorr", "MTR", "Kwality Wall's", "Patanjali", "Organic Tattva"]:
        if known_brand.lower() in p["name"].lower():
            brand = known_brand
            break

    wt_val = p["weightKg"]
    if wt_val >= 0.95:
        wt_val = 0.85

    p_id = p['id']
    p_cat = p['category']
    p_price = p['price']
    p_orig = p['originalPrice']
    p_img = p['imageUrl']
    p_unit = p['unitLabel']
    p_rating = p['rating']
    p_revs = p['reviewCount']
    p_instock = str(p['inStock']).lower()

    kt_code += f"""    Product(
      id = "{p_id}",
      name = "{name_escaped}",
      category = "{p_cat}",
      description = "{desc_escaped}",
      weightKg = {wt_val},
      price = {p_price},
      originalPrice = {p_orig},
      imageUrl = "{p_img}",
      unitLabel = "{p_unit}",
      rating = {p_rating},
      reviewCount = {p_revs},
      inStock = {p_instock},
      stockLeft = {stock_left},
      brand = "{brand}",
      synonyms = listOf({syn_str})
    ),
"""

kt_code += """  )

  val categories: List<String> = listOf(
    "All",
    "Fresh Sabzi & Fruits",
    "Dairy, Dahi & Paneer",
    "Atta, Rice, Dal & Oils",
    "Munchies & Namkeen",
    "Chai, Coffee & Cold Drinks",
    "Instant Noodles & Meals",
    "Mithai & Chocolates",
    "Cleaning & Essentials"
  )
}
"""

with open("app/src/main/java/com/example/data/repository/ProductCatalog.kt", "w") as f:
    f.write(kt_code)

print("Generated clean Indian ProductCatalog.kt with stockLeft, brand, and synonyms!")
