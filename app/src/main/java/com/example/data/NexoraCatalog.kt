package com.example.data

import com.example.R
import com.example.model.BlogArticle
import com.example.model.CatalogCourse
import com.example.model.CourseDoc
import com.example.model.CourseReview
import com.example.model.FaqItem
import com.example.model.InstructorProfile
import com.example.model.LessonItem
import com.example.model.PricingPlan
import com.example.model.QuizQuestion

object NexoraCatalog {

    val categories: List<String> = listOf(
        "All",
        "Web Development",
        "Programming",
        "Computer Science",
        "Artificial Intelligence",
        "Graphic Designing",
        "Cybersecurity",
        "Game Development",
        "Mathematics",
        "Science",
        "English Language",
        "Business Management"
    )

    val aiSubjects: List<String> = listOf(
        "General",
        "Mathematics",
        "Physics",
        "Chemistry",
        "Biology",
        "Computer Science",
        "Programming",
        "English",
        "Urdu",
        "History",
        "Geography",
        "Business",
        "Technology"
    )

    val aiLanguages: List<String> = listOf("English", "Urdu", "Hindi")

    val suggestedAiPrompts: List<String> = listOf(
        "Explain recursion with a simple Python example",
        "Summarize Newton's three laws of motion with daily examples",
        "Create 5 flashcards for HTML5 & CSS3 Grid layout",
        "Explain quadratic equations step-by-step in Urdu",
        "Give me 4 practice MCQs on Cybersecurity basics",
        "How does gradient descent train a neural network?"
    )

    val starterCourses: List<CatalogCourse> = listOf(
        CatalogCourse(
            id = "course_ai_foundations",
            title = "Artificial Intelligence & Neural Foundations",
            subtitle = "From machine learning intuition to modern generative AI systems",
            description = "Build deep conceptual mastery of Artificial Intelligence. Learn how neural networks represent knowledge, how transformers attend to context, and how to design responsible AI-powered applications.",
            category = "Artificial Intelligence",
            instructorName = "Dr. Elena Vance",
            instructorRole = "Lead AI Architect",
            difficulty = "Intermediate",
            durationLabel = "8h 40m",
            rating = 4.9f,
            studentsCount = 14820,
            requiredPlan = "FREE",
            thumbnailRes = R.drawable.img_ai_tutor_banner_1797185187125,
            objectives = listOf(
                "Understand supervised, unsupervised, and reinforcement learning",
                "Trace forward propagation and gradient descent step-by-step",
                "Design effective prompts and context-aware AI workflows",
                "Evaluate model accuracy, bias, and responsible deployment"
            ),
            lessons = listOf(
                LessonItem(
                    id = "ai_l1",
                    number = 1,
                    title = "How Machines Learn Patterns",
                    durationMinutes = 18,
                    summary = "Explore how statistical models move from explicit rules to learning representations directly from labeled and unlabeled datasets.",
                    keyConcepts = listOf("Features & Labels", "Loss Functions", "Train/Test Split", "Overfitting vs Generalization"),
                    studyNotes = "Traditional software follows hand-coded if-else rules. Machine learning instead adjusts numeric weights inside a mathematical function so its predictions gradually match observed outcomes. Measuring performance on unseen test data ensures the model generalizes rather than memorizes.",
                    codeOrFormulaSnippet = "Loss(y, y_hat) = (1/N) * Sum((y_i - y_hat_i)^2)\nw_new = w_old - learning_rate * dLoss/dw",
                    resources = listOf("ML Foundations Cheat Sheet (PDF)", "Interactive Gradient Descent Notes")
                ),
                LessonItem(
                    id = "ai_l2",
                    number = 2,
                    title = "Neural Networks & Activation Functions",
                    durationMinutes = 24,
                    summary = "Deconstruct artificial neurons, hidden layers, ReLU non-linearity, and backpropagation across multi-layer perceptrons.",
                    keyConcepts = listOf("Perceptron", "Weights & Biases", "ReLU Activation", "Backpropagation"),
                    studyNotes = "A single linear layer can only separate straight boundaries. Inserting non-linear activation functions like ReLU (max(0, x)) allows stacked layers to learn curved, hierarchical representations such as edges, shapes, and semantic meaning.",
                    codeOrFormulaSnippet = "def relu(x):\n    return max(0.0, x)\n\nz = sum(w * x for w, x in zip(weights, inputs)) + bias\noutput = relu(z)",
                    resources = listOf("Neural Layer Diagram", "Backpropagation Worked Example")
                ),
                LessonItem(
                    id = "ai_l3",
                    number = 3,
                    title = "Transformers & Self-Attention",
                    durationMinutes = 26,
                    summary = "Discover how modern Large Language Models weigh relationships between every token in a prompt simultaneously.",
                    keyConcepts = listOf("Tokens & Embeddings", "Query-Key-Value Attention", "Context Window", "Next-Token Prediction"),
                    studyNotes = "Instead of reading text strictly one word at a time, self-attention lets every token inspect every other token in parallel. This captures long-range grammar, code structure, and logical dependencies across paragraphs.",
                    codeOrFormulaSnippet = "Attention(Q, K, V) = softmax((Q * K^T) / sqrt(d_k)) * V",
                    resources = listOf("Attention Intuition Guide", "Tokenization Lab Worksheet")
                ),
                LessonItem(
                    id = "ai_l4",
                    number = 4,
                    title = "Responsible AI & Hallucination Mitigation",
                    durationMinutes = 20,
                    summary = "Apply grounding, verification habits, privacy hygiene, and ethical safeguards when integrating AI into learning.",
                    keyConcepts = listOf("Grounding Context", "Verification", "Data Privacy", "Academic Integrity"),
                    studyNotes = "Generative models predict probable continuations and can occasionally sound confident while mistaken. Always cross-check critical calculations, supply verified lesson context, avoid sharing personal private data, and use AI to understand concepts rather than copy blindly.",
                    resources = listOf("Nexora Responsible AI Charter", "Fact-Checking Checklist")
                )
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "ai_q1",
                    prompt = "Why do neural networks require non-linear activation functions like ReLU?",
                    options = listOf(
                        "To learn complex non-linear patterns across stacked layers",
                        "To reduce file size on disk",
                        "To replace the need for training data",
                        "To encrypt model weights"
                    ),
                    correctIndex = 0,
                    explanation = "Without non-linear activations, multiple linear layers collapse into a single linear transformation and cannot model complex relationships."
                ),
                QuizQuestion(
                    id = "ai_q2",
                    prompt = "True or False: Overfitting happens when a model memorizes training data and performs poorly on unseen test data.",
                    options = listOf("True", "False"),
                    correctIndex = 0,
                    explanation = "Overfitting means low training error but high generalization error on new, unseen examples.",
                    questionType = "TRUE_FALSE"
                ),
                QuizQuestion(
                    id = "ai_q3",
                    prompt = "What mechanism enables Transformer models to connect distant words across a long prompt in parallel?",
                    options = listOf("Self-Attention", "Bubble Sort", "DNS Caching", "Static Compilation"),
                    correctIndex = 0,
                    explanation = "Self-attention computes pairwise relevance weights between tokens across the entire context window simultaneously."
                ),
                QuizQuestion(
                    id = "ai_q4",
                    prompt = "What is the best practice when using an AI Tutor for complex homework?",
                    options = listOf(
                        "Ask for step-by-step explanations and verify every key step",
                        "Paste private passwords into the prompt",
                        "Submit generated answers without reading them",
                        "Assume AI never makes mistakes"
                    ),
                    correctIndex = 0,
                    explanation = "Responsible AI learning focuses on conceptual clarity, step-by-step hints, and human verification."
                )
            ),
            reviews = listOf(
                CourseReview("Amina Tariq", 5.0f, "Crystal-clear explanations of self-attention and gradient descent!", "2 weeks ago"),
                CourseReview("Daniel Brooks", 4.8f, "Asking the AI Tutor directly inside each lesson made every formula click.", "1 month ago")
            )
        ),
        CatalogCourse(
            id = "course_fullstack_web",
            title = "Modern Web Engineering: HTML5, CSS3 & ES6+",
            subtitle = "Architect responsive, accessible, production-grade web applications",
            description = "Master semantic HTML5, modern CSS Grid & Flexbox design systems, and asynchronous Vanilla JavaScript (ES6+) to construct fast, interactive web platforms from scratch.",
            category = "Web Development",
            instructorName = "Marcus Sterling",
            instructorRole = "Principal Frontend Architect",
            difficulty = "Beginner",
            durationLabel = "10h 15m",
            rating = 4.8f,
            studentsCount = 21340,
            requiredPlan = "FREE",
            thumbnailRes = R.drawable.img_course_coding_1797185186991,
            objectives = listOf(
                "Structure accessible semantic HTML5 landmarks and forms",
                "Design responsive dark-mode layouts with CSS Grid & Custom Properties",
                "Write modular ES6+ JavaScript using async/await and Fetch API",
                "Optimize Core Web Vitals, SEO metadata, and mobile ergonomics"
            ),
            lessons = listOf(
                LessonItem(
                    id = "web_l1",
                    number = 1,
                    title = "Semantic HTML5 & Accessibility Landmarks",
                    durationMinutes = 16,
                    summary = "Replace generic div soup with meaningful header, nav, main, article, and ARIA attributes for screen readers and SEO.",
                    keyConcepts = listOf("Semantic Tags", "ARIA Labels", "Keyboard Navigation", "Document Outline"),
                    studyNotes = "Semantic elements communicate structure directly to browsers, search engines, and assistive technologies. Always pair form inputs with explicit <label> tags and preserve logical heading hierarchy from h1 to h3.",
                    codeOrFormulaSnippet = "<main aria-label=\"Course Catalog\">\n  <article class=\"course-card\">\n    <h2>Modern Web Engineering</h2>\n  </article>\n</main>",
                    resources = listOf("Semantic HTML Reference", "WCAG Accessibility Checklist")
                ),
                LessonItem(
                    id = "web_l2",
                    number = 2,
                    title = "CSS3 Design Tokens, Flexbox & Grid",
                    durationMinutes = 22,
                    summary = "Craft dark futuristic themes using CSS custom properties, fluid clamp() typography, and 2D CSS Grid layouts.",
                    keyConcepts = listOf("CSS Variables", "Grid Auto-Fit", "Flexbox Alignment", "Responsive Breakpoints"),
                    studyNotes = "Centralizing colors and spacing inside :root custom properties makes dark/light mode switching instantaneous. Combine CSS Grid for page-level tracks with Flexbox for single-axis component alignment.",
                    codeOrFormulaSnippet = ":root {\n  --bg-main: #080D18;\n  --accent-cyan: #38BDF8;\n}\n.grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(280px, 1fr)); gap: 1.5rem; }",
                    resources = listOf("CSS Grid Visual Guide", "Dark Mode Palette Tokens")
                ),
                LessonItem(
                    id = "web_l3",
                    number = 3,
                    title = "Vanilla ES6+ Modules, Async/Await & Fetch",
                    durationMinutes = 25,
                    summary = "Manage application state cleanly with arrow functions, destructuring, Promises, and error-safe API calls.",
                    keyConcepts = listOf("ES Modules", "Promises & Async/Await", "DOM Event Delegation", "Error Handling"),
                    studyNotes = "Always check response.ok when using fetch(), because HTTP 404 or 500 statuses do not automatically reject a Promise. Separate API communication into dedicated service modules so UI rendering stays clean.",
                    codeOrFormulaSnippet = "async function loadCourse(id) {\n  const res = await fetch(`/api/courses/\${id}`);\n  if (!res.ok) throw new Error('Failed to load course');\n  return res.json();\n}",
                    resources = listOf("ES6+ Modern Syntax Sheet", "Async Error Handling Patterns")
                ),
                LessonItem(
                    id = "web_l4",
                    number = 4,
                    title = "Performance, SEO & Secure Frontend Practices",
                    durationMinutes = 19,
                    summary = "Prevent XSS vulnerabilities, sanitize rendered text with textContent, and optimize image loading.",
                    keyConcepts = listOf("XSS Prevention", "textContent vs innerHTML", "Lazy Loading", "Meta Tags"),
                    studyNotes = "Never inject untrusted user strings into innerHTML. Prefer textContent or explicit DOM node creation, and keep private API keys strictly on backend servers.",
                    resources = listOf("Frontend Security Checklist", "Core Web Vitals Guide")
                )
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "web_q1",
                    prompt = "Which DOM property safely inserts plain user text without executing embedded HTML scripts?",
                    options = listOf("element.textContent", "element.innerHTML", "document.write", "eval()"),
                    correctIndex = 0,
                    explanation = "textContent treats input strictly as plain text, preventing Cross-Site Scripting (XSS)."
                ),
                QuizQuestion(
                    id = "web_q2",
                    prompt = "True or False: CSS Grid is designed for two-dimensional layouts (rows and columns simultaneously).",
                    options = listOf("True", "False"),
                    correctIndex = 0,
                    explanation = "CSS Grid controls both rows and columns at once, while Flexbox focuses on one-dimensional tracks.",
                    questionType = "TRUE_FALSE"
                ),
                QuizQuestion(
                    id = "web_q3",
                    prompt = "Why should you check `response.ok` after calling `await fetch(url)`?",
                    options = listOf(
                        "Fetch only rejects on network failures, not HTTP 404/500 responses",
                        "Fetch automatically retries 10 times unless checked",
                        "response.ok parses JSON automatically",
                        "It is required to enable CSS animations"
                    ),
                    correctIndex = 0,
                    explanation = "HTTP error statuses still resolve the fetch Promise, so verifying response.ok catches server/client HTTP errors."
                )
            ),
            reviews = listOf(
                CourseReview("Bilal Ahmed", 4.9f, "Best structured Vanilla JS + CSS3 curriculum I have taken.", "5 days ago"),
                CourseReview("Sophia Lin", 4.7f, "Clean examples and practical security habits.", "3 weeks ago")
            )
        ),
        CatalogCourse(
            id = "course_python_algorithms",
            title = "Python Programming & Data Structures",
            subtitle = "Solve algorithmic challenges with clean, idiomatic Python",
            description = "Master Python fundamentals, recursion, hash maps, trees, graphs, and Big-O complexity analysis with guided debugging labs and practice exams.",
            category = "Programming",
            instructorName = "Prof. Tariq Mahmood",
            instructorRole = "Computer Science Fellow",
            difficulty = "Beginner",
            durationLabel = "9h 20m",
            rating = 4.9f,
            studentsCount = 18910,
            requiredPlan = "FREE",
            thumbnailRes = R.drawable.img_course_coding_1797185186991,
            objectives = listOf(
                "Write clean Python functions, comprehensions, and classes",
                "Analyze time and space complexity using Big-O notation",
                "Implement stacks, queues, hash maps, and binary search",
                "Debug recursive algorithms systematically"
            ),
            lessons = listOf(
                LessonItem(
                    id = "py_l1",
                    number = 1,
                    title = "Python Core Types & Control Flow",
                    durationMinutes = 18,
                    summary = "Master lists, tuples, dictionaries, sets, and readable Pythonic iteration.",
                    keyConcepts = listOf("Mutable vs Immutable", "List Comprehensions", "Dict Lookups O(1)", "Slicing"),
                    studyNotes = "Choosing the right collection drastically affects speed. Checking membership (`x in my_set`) takes O(1) average time in a set or dictionary versus O(n) in a list.",
                    codeOrFormulaSnippet = "squares = [n * n for n in range(1, 6)]\nfreq = {}\nfor ch in 'nexora':\n    freq[ch] = freq.get(ch, 0) + 1",
                    resources = listOf("Python Data Types Summary", "Complexity Table")
                ),
                LessonItem(
                    id = "py_l2",
                    number = 2,
                    title = "Recursion & Divide-and-Conquer",
                    durationMinutes = 24,
                    summary = "Break complex problems into base cases and smaller recursive subproblems.",
                    keyConcepts = listOf("Base Case", "Recursive Step", "Call Stack", "Binary Search O(log n)"),
                    studyNotes = "Every recursive function needs a guaranteed base case that stops recursion and a step that moves strictly closer to that base case. Binary search halves the search range each iteration for O(log n) lookup.",
                    codeOrFormulaSnippet = "def binary_search(arr, target, lo=0, hi=None):\n    if hi is None: hi = len(arr) - 1\n    if lo > hi: return -1\n    mid = (lo + hi) // 2\n    if arr[mid] == target: return mid\n    return binary_search(arr, target, lo, mid-1) if target < arr[mid] else binary_search(arr, target, mid+1, hi)",
                    resources = listOf("Call Stack Visualizer Notes", "10 Recursion Exercises")
                ),
                LessonItem(
                    id = "py_l3",
                    number = 3,
                    title = "Big-O Complexity & Debugging Strategies",
                    durationMinutes = 20,
                    summary = "Measure algorithmic scaling and diagnose edge-case bugs with structured unit tests.",
                    keyConcepts = listOf("O(1), O(log n), O(n), O(n log n)", "Space Complexity", "Edge Cases", "Assertions"),
                    studyNotes = "Test empty inputs, single-element inputs, duplicates, and boundary indices before assuming an algorithm is bug-free.",
                    resources = listOf("Big-O Reference Poster", "Debugging Checklist")
                )
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "py_q1",
                    prompt = "What is the average time complexity of checking if a key exists in a Python dictionary?",
                    options = listOf("O(1)", "O(n)", "O(n^2)", "O(n log n)"),
                    correctIndex = 0,
                    explanation = "Dictionaries use hash tables, providing constant O(1) average-case lookup."
                ),
                QuizQuestion(
                    id = "py_q2",
                    prompt = "What happens if a recursive function lacks a reachable base case?",
                    options = listOf("RecursionError / Stack Overflow", "It automatically returns 0", "It runs in O(1) time", "It converts into a for-loop"),
                    correctIndex = 0,
                    explanation = "Without a base case, calls keep pushing frames onto the call stack until Python raises RecursionError."
                ),
                QuizQuestion(
                    id = "py_q3",
                    prompt = "True or False: Binary search requires the input array to be sorted.",
                    options = listOf("True", "False"),
                    correctIndex = 0,
                    explanation = "Binary search discards half the search space based on ordering, which only works on sorted sequences.",
                    questionType = "TRUE_FALSE"
                )
            ),
            reviews = listOf(
                CourseReview("Zainab Raza", 5.0f, "Recursion finally makes sense! Great Urdu explanations from the AI Tutor too.", "1 week ago")
            )
        ),
        CatalogCourse(
            id = "course_quantum_physics_math",
            title = "Applied Calculus & Physics Essentials",
            subtitle = "Connect derivatives, integrals, and classical mechanics intuitively",
            description = "Bridge mathematics and physics through real-world motion, vectors, rates of change, and energy conservation with visual step-by-step problem solving.",
            category = "Mathematics",
            instructorName = "Dr. Aris Thorne",
            instructorRole = "STEM Curriculum Director",
            difficulty = "Intermediate",
            durationLabel = "7h 50m",
            rating = 4.8f,
            studentsCount = 9640,
            requiredPlan = "PRO",
            thumbnailRes = R.drawable.img_course_science_1797185187758,
            objectives = listOf(
                "Interpret derivatives as instantaneous rates of change",
                "Apply kinematic equations to projectile and linear motion",
                "Compute definite integrals as accumulated area",
                "Solve vector decomposition and Newton's Second Law problems"
            ),
            lessons = listOf(
                LessonItem(
                    id = "math_l1",
                    number = 1,
                    title = "Limits & Derivatives as Velocity",
                    durationMinutes = 22,
                    summary = "Visualize how average velocity over shrinking intervals becomes instantaneous velocity.",
                    keyConcepts = listOf("Secant vs Tangent", "Power Rule", "Velocity = dx/dt", "Acceleration = dv/dt"),
                    studyNotes = "Position, velocity, and acceleration form a derivative chain. Differentiating position x(t) yields velocity v(t), and differentiating velocity yields acceleration a(t).",
                    codeOrFormulaSnippet = "d/dx (x^n) = n * x^(n - 1)\nv(t) = dx/dt,   a(t) = dv/dt",
                    resources = listOf("Derivative Rules Card", "Kinematics Practice Sheet")
                ),
                LessonItem(
                    id = "math_l2",
                    number = 2,
                    title = "Newton's Laws & Force Diagrams",
                    durationMinutes = 25,
                    summary = "Break forces into horizontal and vertical vector components to predict acceleration accurately.",
                    keyConcepts = listOf("Inertia", "F = m * a", "Action-Reaction", "Free-Body Diagrams"),
                    studyNotes = "Always draw a free-body diagram first. Sum forces independently along x and y axes before solving for acceleration.",
                    codeOrFormulaSnippet = "Sum(F_x) = m * a_x\nSum(F_y) = m * a_y\nF_gravity = m * g  (g = 9.81 m/s^2)",
                    resources = listOf("Free-Body Diagram Workbook", "Solved Dynamics Problems")
                ),
                LessonItem(
                    id = "math_l3",
                    number = 3,
                    title = "Integrals & Conservation of Energy",
                    durationMinutes = 21,
                    summary = "Connect work done by a variable force to kinetic and potential energy transformations.",
                    keyConcepts = listOf("Area Under Curve", "Work = Integral(F dx)", "Kinetic Energy", "Potential Energy"),
                    studyNotes = "In an isolated system without friction, total mechanical energy (KE + PE) remains constant throughout motion.",
                    codeOrFormulaSnippet = "KE = (1/2) * m * v^2\nPE = m * g * h\nKE_1 + PE_1 = KE_2 + PE_2",
                    resources = listOf("Energy Conservation Formula Sheet")
                )
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "math_q1",
                    prompt = "What is the derivative of f(x) = 3x^4 with respect to x?",
                    options = listOf("12x^3", "4x^3", "12x^4", "3x^3"),
                    correctIndex = 0,
                    explanation = "By the power rule: 3 * 4 * x^(4-1) = 12x^3."
                ),
                QuizQuestion(
                    id = "math_q2",
                    prompt = "If a 5 kg object accelerates at 4 m/s^2, what is the net force acting on it?",
                    options = listOf("20 N", "9 N", "1.25 N", "40 N"),
                    correctIndex = 0,
                    explanation = "Using Newton's Second Law, F = m * a = 5 kg * 4 m/s^2 = 20 N."
                ),
                QuizQuestion(
                    id = "math_q3",
                    prompt = "True or False: The derivative of position with respect to time gives instantaneous velocity.",
                    options = listOf("True", "False"),
                    correctIndex = 0,
                    explanation = "Instantaneous velocity is defined as v(t) = dx/dt.",
                    questionType = "TRUE_FALSE"
                )
            ),
            reviews = listOf(
                CourseReview("Omar Farooq", 4.9f, "Finally connected calculus formulas with physics intuition.", "2 weeks ago")
            )
        ),
        CatalogCourse(
            id = "course_cybersecurity_defense",
            title = "Cybersecurity & Zero-Trust Defense",
            subtitle = "Protect modern cloud systems, networks, and web identities",
            description = "Learn threat modeling, encryption fundamentals, authentication hardening, OWASP Top 10 defenses, and network security monitoring.",
            category = "Cybersecurity",
            instructorName = "Nadia Al-Mansoor",
            instructorRole = "Cloud Security Engineer",
            difficulty = "Advanced",
            durationLabel = "6h 45m",
            rating = 4.9f,
            studentsCount = 11250,
            requiredPlan = "PRO",
            thumbnailRes = R.drawable.img_course_coding_1797185186991,
            objectives = listOf(
                "Apply Zero-Trust principles and least-privilege access control",
                "Understand TLS encryption, hashing, and password salting",
                "Defend against SQL injection, XSS, and CSRF attacks",
                "Audit API endpoints and cloud database security rules"
            ),
            lessons = listOf(
                LessonItem(
                    id = "sec_l1",
                    number = 1,
                    title = "Zero-Trust Architecture & Least Privilege",
                    durationMinutes = 20,
                    summary = "Verify every identity and request explicitly rather than trusting network location.",
                    keyConcepts = listOf("Verify Explicitly", "Least Privilege", "Assume Breach", "RBAC vs ABAC"),
                    studyNotes = "Never rely on client-side checks alone. Enforce authorization at the server or database rule layer for every read, list, create, update, and delete operation.",
                    resources = listOf("Zero-Trust Architecture Map")
                ),
                LessonItem(
                    id = "sec_l2",
                    number = 2,
                    title = "Cryptography: Hashing vs Encryption",
                    durationMinutes = 22,
                    summary = "Distinguish one-way salted password hashes from reversible symmetric and asymmetric encryption.",
                    keyConcepts = listOf("SHA-256 / Argon2", "Salting", "AES-256", "Public-Key TLS"),
                    studyNotes = "Passwords should always be salted and hashed using a slow adaptive algorithm like Argon2 or bcrypt—never encrypted reversibly or stored in plaintext.",
                    resources = listOf("Cryptography Quick Guide")
                ),
                LessonItem(
                    id = "sec_l3",
                    number = 3,
                    title = "Defending Against OWASP Top 10",
                    durationMinutes = 24,
                    summary = "Eliminate injection flaws, broken access controls, and exposed credentials.",
                    keyConcepts = listOf("Parameterized Queries", "Output Encoding", "Secret Management", "Rate Limiting"),
                    studyNotes = "Always parameterize database queries, validate payload schemas strictly, and keep private keys out of frontend bundles and source repositories.",
                    resources = listOf("OWASP Defense Playbook")
                )
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "sec_q1",
                    prompt = "What is the primary defense against SQL Injection attacks?",
                    options = listOf(
                        "Parameterized queries / prepared statements",
                        "Hiding the login button with CSS",
                        "Encoding SQL strings in Base64",
                        "Using longer table names"
                    ),
                    correctIndex = 0,
                    explanation = "Parameterized queries strictly separate SQL instructions from user-supplied data."
                ),
                QuizQuestion(
                    id = "sec_q2",
                    prompt = "True or False: Hashing is a one-way transformation, whereas encryption is reversible with the right key.",
                    options = listOf("True", "False"),
                    correctIndex = 0,
                    explanation = "Cryptographic hashes cannot be inverted back to plaintext, making them ideal for password verification.",
                    questionType = "TRUE_FALSE"
                )
            ),
            reviews = listOf(
                CourseReview("Hamza Siddiqui", 5.0f, "Practical, up-to-date cloud security lessons.", "1 week ago")
            )
        ),
        CatalogCourse(
            id = "course_english_business",
            title = "Executive English & Strategic Business",
            subtitle = "Communicate clearly, lead teams, and pitch ideas globally",
            description = "Elevate professional writing, presentation clarity, analytical reading, and modern digital business strategy for students and emerging leaders.",
            category = "Business Management",
            instructorName = "Clara Henderson",
            instructorRole = "Communication & Strategy Coach",
            difficulty = "Beginner",
            durationLabel = "5h 30m",
            rating = 4.7f,
            studentsCount = 8420,
            requiredPlan = "PREMIUM",
            thumbnailRes = R.drawable.img_course_science_1797185187758,
            objectives = listOf(
                "Structure persuasive executive memos and academic essays",
                "Master active voice, precision vocabulary, and clarity",
                "Evaluate product-market fit and unit economics",
                "Present technical concepts to non-technical audiences"
            ),
            lessons = listOf(
                LessonItem(
                    id = "biz_l1",
                    number = 1,
                    title = "Pyramid Principle & Crisp Writing",
                    durationMinutes = 16,
                    summary = "Lead with your core conclusion, then support it with logical grouped arguments.",
                    keyConcepts = listOf("Bottom Line Up Front", "Active Voice", "Parallel Structure", "Audience Framing"),
                    studyNotes = "Busy readers appreciate clarity on line one. State your recommendation clearly, then follow with 3 concise supporting pillars backed by evidence.",
                    resources = listOf("Executive Writing Template")
                ),
                LessonItem(
                    id = "biz_l2",
                    number = 2,
                    title = "Digital Strategy & Value Propositions",
                    durationMinutes = 20,
                    summary = "Identify customer pain points, design differentiated solutions, and measure retention.",
                    keyConcepts = listOf("Value Proposition", "Customer Discovery", "Retention Metrics", "Pricing Tiers"),
                    studyNotes = "Strong products solve a recurring, high-value problem noticeably better than alternatives. Measure real student/customer outcomes rather than vanity downloads.",
                    resources = listOf("Lean Canvas Worksheet")
                )
            ),
            quizQuestions = listOf(
                QuizQuestion(
                    id = "biz_q1",
                    prompt = "In the Pyramid Principle of communication, where should you place your main conclusion?",
                    options = listOf("At the very beginning", "Hidden in the appendix", "In the final footnote", "Only if asked later"),
                    correctIndex = 0,
                    explanation = "Leading with the conclusion gives readers immediate clarity and frames all supporting points."
                )
            ),
            reviews = listOf(
                CourseReview("Sana Mir", 4.8f, "Improved my technical presentations immediately.", "3 weeks ago")
            )
        )
    )

    fun fromFirestoreCourse(doc: CourseDoc): CatalogCourse {
        val sampleLessons = (1..doc.lessonCount.toInt().coerceIn(1, 8)).map { idx ->
            LessonItem(
                id = "${doc.id}_l$idx",
                number = idx,
                title = if (idx == 1) "Foundations of ${doc.title}" else "Module $idx: Applied Practice & Deep Dive",
                durationMinutes = 15 + idx * 3,
                summary = doc.description,
                keyConcepts = doc.objectives.takeIf { it.isNotEmpty() } ?: listOf(doc.category, doc.difficulty),
                studyNotes = "Instructor-authored lesson for ${doc.title} (${doc.category}). Use 'Ask AI About This Lesson' below to generate custom study notes, worked examples, or flashcards tailored to your level.",
                resources = listOf("${doc.title} Study Guide")
            )
        }
        val defaultQuiz = listOf(
            QuizQuestion(
                id = "${doc.id}_q1",
                prompt = "Which primary discipline does '${doc.title}' focus on?",
                options = listOf(doc.category, "Ancient Cartography", "Marine Salvage", "Unrelated Topic"),
                correctIndex = 0,
                explanation = "This course is authored in the ${doc.category} track at ${doc.difficulty} level."
            ),
            QuizQuestion(
                id = "${doc.id}_q2",
                prompt = "True or False: Consistent active recall and testing improves long-term mastery of ${doc.category}.",
                options = listOf("True", "False"),
                correctIndex = 0,
                explanation = "Active recall and spaced practice are proven to strengthen retention.",
                questionType = "TRUE_FALSE"
            )
        )
        return CatalogCourse(
            id = doc.id,
            title = doc.title,
            subtitle = "Instructor-authored ${doc.category} course",
            description = doc.description,
            category = doc.category,
            instructorName = doc.authorName,
            instructorRole = "Nexora Instructor",
            difficulty = doc.difficulty,
            durationLabel = doc.durationLabel,
            rating = 4.9f,
            studentsCount = 1,
            requiredPlan = "FREE",
            thumbnailRes = if (doc.category in listOf("Mathematics", "Science", "Business Management", "English Language"))
                R.drawable.img_course_science_1797185187758 else R.drawable.img_course_coding_1797185186991,
            objectives = doc.objectives.ifEmpty { listOf("Master core concepts of ${doc.title}") },
            lessons = sampleLessons,
            quizQuestions = defaultQuiz,
            reviews = emptyList(),
            customAuthorId = doc.authorId,
            approvalStatus = doc.approvalStatus
        )
    }

    val instructors: List<InstructorProfile> = listOf(
        InstructorProfile("inst_1", "Dr. Elena Vance", "Lead AI Architect", "Artificial Intelligence", "12+ years researching neural systems and accessible AI curricula for global learners.", 6, 4.9f),
        InstructorProfile("inst_2", "Marcus Sterling", "Principal Frontend Architect", "Web Development", "Former staff web architect specializing in semantic HTML5, CSS Grid, and scalable JavaScript.", 8, 4.8f),
        InstructorProfile("inst_3", "Prof. Tariq Mahmood", "Computer Science Fellow", "Programming & Algorithms", "Passionate mentor teaching Python, algorithms, and competitive problem solving in English & Urdu.", 5, 4.9f),
        InstructorProfile("inst_4", "Nadia Al-Mansoor", "Cloud Security Engineer", "Cybersecurity", "Zero-trust cloud defender focused on real-world application security and cryptography.", 4, 4.9f)
    )

    val blogArticles: List<BlogArticle> = listOf(
        BlogArticle(
            id = "blog_1",
            title = "How Context-Aware AI Tutors Accelerate Concept Mastery",
            category = "AI News & Learning",
            readTimeMinutes = 5,
            author = "Dr. Elena Vance",
            dateLabel = "Dec 10, 2026",
            excerpt = "Why pairing structured video lessons with an AI Tutor that understands your current chapter outperforms passive watching.",
            bodyParagraphs = listOf(
                "Passive video watching creates an illusion of competence: everything makes sense while the instructor speaks, yet solving a fresh problem later feels difficult.",
                "Context-aware AI tutoring closes that gap immediately. When you pause a lesson and ask Nexora AI Tutor for a simpler analogy, a worked step-by-step hint, or an explanation in Urdu or Hindi, active recall kicks in.",
                "To get the highest value from AI assistance, ask 'Why does step 2 work?' or 'Give me a hint without the final answer' instead of asking for direct copy-paste solutions."
            ),
            coverRes = R.drawable.img_ai_tutor_banner_1797185187125
        ),
        BlogArticle(
            id = "blog_2",
            title = "Mastering Modern JavaScript & Clean Architecture in 2026",
            category = "Programming Tutorials",
            readTimeMinutes = 6,
            author = "Marcus Sterling",
            dateLabel = "Dec 04, 2026",
            excerpt = "Core fundamentals of ES6+ modules, async/await error boundaries, and semantic accessibility that outlast every trend.",
            bodyParagraphs = listOf(
                "Frameworks evolve quickly, but rock-solid fundamentals in HTML5 semantics, CSS Grid layout engines, and asynchronous JavaScript remain timeless superpowers.",
                "Keep state predictable, separate API transport from rendering functions, and always validate user input both on the client for instant UX and on the server for security."
            ),
            coverRes = R.drawable.img_course_coding_1797185186991
        ),
        BlogArticle(
            id = "blog_3",
            title = "Active Recall & Spaced Repetition: A Science-Backed Study Routine",
            category = "Study Tips",
            readTimeMinutes = 4,
            author = "Dr. Aris Thorne",
            dateLabel = "Nov 28, 2026",
            excerpt = "Build a 30-minute daily review habit using quizzes, AI-generated flashcards, and self-explanation.",
            bodyParagraphs = listOf(
                "Re-reading highlighted textbooks feels productive but produces low long-term retention. Cognitive science consistently shows that retrieving information from memory strengthens neural pathways.",
                "After every Nexora lesson, complete the timed quiz and ask Nexora AI Tutor to generate 5 concise flashcards targeting the concepts you found trickiest."
            ),
            coverRes = R.drawable.img_course_science_1797185187758
        ),
        BlogArticle(
            id = "blog_4",
            title = "Building a High-Impact Tech Portfolio While Studying",
            category = "Career Guidance",
            readTimeMinutes = 5,
            author = "Clara Henderson",
            dateLabel = "Nov 19, 2026",
            excerpt = "Turn verified course certificates and capstone projects into compelling proof of engineering readiness.",
            bodyParagraphs = listOf(
                "Hiring managers value tangible proof that you can ship clean solutions and explain your trade-offs clearly.",
                "Pair each verified Nexora certificate with a concise project write-up explaining the problem solved, architecture decisions, and measurable outcomes."
            ),
            coverRes = R.drawable.img_hero_nexora_1797185185281
        )
    )

    val pricingPlans: List<PricingPlan> = listOf(
        PricingPlan(
            id = "FREE",
            name = "FREE",
            priceMonthly = "$0 / mo",
            tagline = "Start learning with essential courses & AI Tutor",
            aiQuotaLabel = "25 AI Tutor prompts / day",
            features = listOf(
                "Access to free foundational courses",
                "Student dashboard & lesson progress sync",
                "Interactive quizzes & verified certificates",
                "Nexora AI Tutor (English, Urdu & Hindi)"
            )
        ),
        PricingPlan(
            id = "PRO",
            name = "PRO",
            priceMonthly = "$19 / mo",
            tagline = "Unlock advanced STEM & engineering tracks",
            aiQuotaLabel = "250 AI Tutor prompts / day",
            features = listOf(
                "Everything in Free plan",
                "Full access to Pro courses & downloadable resources",
                "Context-aware lesson AI study guides & flashcards",
                "Detailed quiz analytics & instructor Q&A"
            ),
            highlighted = true
        ),
        PricingPlan(
            id = "PREMIUM",
            name = "PREMIUM",
            priceMonthly = "$39 / mo",
            tagline = "Complete mastery with priority mentorship",
            aiQuotaLabel = "Unlimited priority AI Tutor allowance",
            features = listOf(
                "All Pro courses & executive tracks",
                "Highest AI Tutor usage allowance & priority responses",
                "1-on-1 career portfolio review sessions",
                "Priority support & early beta features"
            )
        )
    )

    val faqItems: List<FaqItem> = listOf(
        FaqItem(
            "How does Nexora AI Tutor help with my courses?",
            "Nexora AI Tutor is powered by live Gemini AI via Firebase AI Logic. You can chat in English, Urdu, or Hindi, ask homework or coding questions, generate flashcards and revision notes, or click 'Ask AI About This Lesson' inside any course lesson for context-aware explanations."
        ),
        FaqItem(
            "Are Nexora certificates verifiable?",
            "Yes! When you complete a course or pass its examination, Nexora generates a unique Certificate ID saved to Cloud Firestore and registered in our verification registry so anyone can verify authenticity instantly."
        ),
        FaqItem(
            "Can instructors publish their own courses?",
            "Yes. Open the Instructor Studio from the Hub tab to create courses, define learning objectives, set difficulty and lesson count, and submit them for Admin approval."
        ),
        FaqItem(
            "Can AI Tutor answers ever contain mistakes?",
            "Like all AI systems, Nexora AI Tutor can occasionally make mistakes. It is designed to explain concepts step-by-step and guide your understanding—always double-check critical calculations and exam facts."
        )
    )
}
