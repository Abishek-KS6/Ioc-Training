import { useState } from "react";
import "./App.css";

const FILTERS = ["All", "Active", "Completed"];

const EMOJI_MAP = ["🎯", "🚀", "💡", "📌", "🔥", "🌟", "🎨", "🛠️", "📚", "🎵"];

function getRandomEmoji() {
  return EMOJI_MAP[Math.floor(Math.random() * EMOJI_MAP.length)];
}

export default function App() {
  const [todos, setTodos] = useState([
    { id: 1, text: "Build something awesome with React", completed: false, emoji: "🚀", priority: "high" },
    { id: 2, text: "Learn useState and useEffect hooks", completed: true, emoji: "📚", priority: "medium" },
    { id: 3, text: "Style components with CSS", completed: false, emoji: "🎨", priority: "low" },
  ]);
  const [input, setInput] = useState("");
  const [priority, setPriority] = useState("medium");
  const [filter, setFilter] = useState("All");
  const [editId, setEditId] = useState(null);
  const [editText, setEditText] = useState("");

  const addTodo = () => {
    if (!input.trim()) return;
    setTodos([
      ...todos,
      {
        id: Date.now(),
        text: input.trim(),
        completed: false,
        emoji: getRandomEmoji(),
        priority,
      },
    ]);
    setInput("");
  };

  const toggleTodo = (id) => {
    setTodos(todos.map((t) => (t.id === id ? { ...t, completed: !t.completed } : t)));
  };

  const deleteTodo = (id) => {
    setTodos(todos.filter((t) => t.id !== id));
  };

  const startEdit = (todo) => {
    setEditId(todo.id);
    setEditText(todo.text);
  };

  const saveEdit = () => {
    if (!editText.trim()) return;
    setTodos(todos.map((t) => (t.id === editId ? { ...t, text: editText.trim() } : t)));
    setEditId(null);
    setEditText("");
  };

  const clearCompleted = () => {
    setTodos(todos.filter((t) => !t.completed));
  };

  const filtered = todos.filter((t) => {
    if (filter === "Active") return !t.completed;
    if (filter === "Completed") return t.completed;
    return true;
  });

  const completedCount = todos.filter((t) => t.completed).length;
  const progress = todos.length ? Math.round((completedCount / todos.length) * 100) : 0;

  return (
    <div className="app">
      {/* Header */}
      <header className="header">
        <div className="header-title">
          <span className="header-icon">✅</span>
          <h1>My Tasks</h1>
        </div>
        <p className="header-sub">Stay organised, stay awesome.</p>

        {/* Progress Bar */}
        <div className="progress-wrap">
          <div className="progress-info">
            <span>{completedCount} of {todos.length} done</span>
            <span>{progress}%</span>
          </div>
          <div className="progress-bar">
            <div className="progress-fill" style={{ width: `${progress}%` }} />
          </div>
        </div>
      </header>

      {/* Input Area */}
      <div className="input-section">
        <div className="input-row">
          <input
            className="task-input"
            type="text"
            placeholder="What needs to be done? ✍️"
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onKeyDown={(e) => e.key === "Enter" && addTodo()}
          />
          <button className="add-btn" onClick={addTodo}>
            + Add
          </button>
        </div>
        <div className="priority-row">
          <span className="priority-label">Priority:</span>
          {["low", "medium", "high"].map((p) => (
            <button
              key={p}
              className={`priority-btn priority-${p} ${priority === p ? "active" : ""}`}
              onClick={() => setPriority(p)}
            >
              {p === "low" ? "🟢 Low" : p === "medium" ? "🟡 Medium" : "🔴 High"}
            </button>
          ))}
        </div>
      </div>

      {/* Filter Tabs */}
      <div className="filter-tabs">
        {FILTERS.map((f) => (
          <button
            key={f}
            className={`filter-btn ${filter === f ? "active" : ""}`}
            onClick={() => setFilter(f)}
          >
            {f}
          </button>
        ))}
        {completedCount > 0 && (
          <button className="clear-btn" onClick={clearCompleted}>
            🗑 Clear Done
          </button>
        )}
      </div>

      {/* Task List */}
      <ul className="todo-list">
        {filtered.length === 0 && (
          <li className="empty-state">
            <span>🎉</span>
            <p>{filter === "Completed" ? "No completed tasks yet!" : "Nothing here — add a task above!"}</p>
          </li>
        )}
        {filtered.map((todo) => (
          <li key={todo.id} className={`todo-item priority-border-${todo.priority} ${todo.completed ? "done" : ""}`}>
            <button className="check-btn" onClick={() => toggleTodo(todo.id)}>
              {todo.completed ? "✅" : "⬜"}
            </button>

            <span className="todo-emoji">{todo.emoji}</span>

            {editId === todo.id ? (
              <input
                className="edit-input"
                value={editText}
                onChange={(e) => setEditText(e.target.value)}
                onKeyDown={(e) => e.key === "Enter" && saveEdit()}
                autoFocus
              />
            ) : (
              <span className={`todo-text ${todo.completed ? "strikethrough" : ""}`}>
                {todo.text}
              </span>
            )}

            <div className="todo-actions">
              {editId === todo.id ? (
                <button className="save-btn" onClick={saveEdit}>💾</button>
              ) : (
                <button className="edit-btn" onClick={() => startEdit(todo)}>✏️</button>
              )}
              <button className="delete-btn" onClick={() => deleteTodo(todo.id)}>🗑</button>
            </div>
          </li>
        ))}
      </ul>

      <footer className="footer">
        <p>Built with ⚛️ React · Day 1</p>
      </footer>
    </div>
  );
}
