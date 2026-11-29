import { useEffect, useState } from 'react'
import './App.css'

type ApiHealth = {
  status: string
  service: string
}

function App() {
  const [health, setHealth] = useState<ApiHealth | null>(null)

  useEffect(() => {
    fetch('/api/health')
      .then((response) => {
        if (!response.ok) {
          throw new Error('API indisponível')
        }
        return response.json() as Promise<ApiHealth>
      })
      .then(setHealth)
      .catch(() => setHealth(null))
  }, [])

  return (
    <main className="dashboard">
      <header className="topbar">
        <div>
          <p className="eyebrow">Stocks Monitoring</p>
          <h1>Painel de monitoramento</h1>
        </div>
        <span className={`connection ${health ? 'online' : ''}`}>
          <span className="status-dot" />
          {health ? 'API conectada' : 'API desconectada'}
        </span>
      </header>

      <section className="welcome-card">
        <p className="eyebrow">Nova versão Web</p>
        <h2>Estrutura inicial pronta</h2>
        <p>
          Este projeto será desenvolvido em etapas. As cotações, os eventos de
          mercado e as topologias Kafka Streams serão migrados do sistema
          original gradualmente.
        </p>
        <div className="integration">
          <span className="status-dot" />
          {health ? `${health.service}: ${health.status}` : 'Inicie a API para conectar'}
        </div>
      </section>
    </main>
  )
}

export default App
