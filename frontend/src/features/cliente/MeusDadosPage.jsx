import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { api } from '../../lib/http'
import { useAsync, useDocumentTitle } from '../../lib/hooks'
import { digits, isEmail, maskPhone } from '../../lib/format'
import { useCliente } from '../../context/ClienteContext'
import { useToast } from '../../context/ToastContext'
import { Field, PasswordInput } from '../../components/ui/Field'
import Button from '../../components/ui/Button'
import { ConfirmDialog } from '../../components/ui/Modal'
import { ErrorState, Loading } from '../../components/ui/States'

const SENHA_VAZIA = { atual: '', nova: '' }

/** Valida os dados pessoais com as mesmas regras do cadastro do cliente. */
const validarDados = (f) => {
  const e = {}
  if (!f.nome.trim()) e.nome = 'Informe seu nome.'
  if (!isEmail(f.email.trim())) e.email = 'Informe um e-mail válido.'
  if (![10, 11].includes(digits(f.telefone).length)) e.telefone = 'Informe o telefone com DDD.'
  return e
}

/** Dados pessoais e conta do cliente logado: dados, troca de senha e exclusao (LGPD). */
export default function MeusDadosPage() {
  useDocumentTitle('Meus dados')
  const toast = useToast()
  const navigate = useNavigate()
  const { sair, atualizarUsuario } = useCliente()
  const { data, loading, error, reload } = useAsync(() => api.get('/cliente/conta', { as: 'cliente' }), [])

  // edicao: valores digitados ainda nao salvos; null = mostra o que veio do servidor
  const [edicao, setEdicao] = useState(null)
  const [salvandoDados, setSalvandoDados] = useState(false)
  const [senha, setSenha] = useState(SENHA_VAZIA)
  const [salvandoSenha, setSalvandoSenha] = useState(false)
  const [confirmarExclusao, setConfirmarExclusao] = useState(false)

  const doServidor = data ? { nome: data.nome || '', email: data.email || '', telefone: maskPhone(data.telefone || '') } : null
  const form = edicao || doServidor
  const erros = form ? validarDados(form) : {}
  const alterado = form && doServidor && (form.nome !== doServidor.nome || form.email !== doServidor.email || form.telefone !== doServidor.telefone)
  const mudar = (campo) => (e) => {
    const valor = campo === 'telefone' ? maskPhone(e.target.value) : e.target.value
    setEdicao({ ...form, [campo]: valor })
  }

  const salvarDados = async (e) => {
    e.preventDefault()
    setSalvandoDados(true)
    try {
      const novo = { nome: form.nome.trim(), email: form.email.trim(), telefone: digits(form.telefone) }
      await api.put('/cliente/conta', novo, { as: 'cliente' })
      toast.success('Dados atualizados.')
      atualizarUsuario({ nome: novo.nome, email: novo.email })
      setEdicao(null)
      reload()
    } catch (err) {
      toast.error(err.message)
    } finally {
      setSalvandoDados(false)
    }
  }

  const trocarSenha = async (e) => {
    e.preventDefault()
    setSalvandoSenha(true)
    try {
      await api.put('/cliente/conta/senha', { senhaAtual: senha.atual, novaSenha: senha.nova }, { as: 'cliente' })
      toast.success('Senha alterada.')
      setSenha(SENHA_VAZIA)
    } catch (err) {
      toast.error(err.message)
    } finally {
      setSalvandoSenha(false)
    }
  }

  // o ConfirmDialog pede a senha e repassa aqui; erro (senha errada) aparece dentro do dialogo
  const excluirConta = async (senhaConfirmada) => {
    await api.post('/cliente/conta/excluir', { senha: senhaConfirmada }, { as: 'cliente' })
    setConfirmarExclusao(false)
    await sair() // a conta ja foi excluida no servidor; so limpa a sessao do navegador
    navigate('/acesso')
  }

  if (loading && !data) return <Loading />
  if (error) return <ErrorState error={error} onRetry={reload} />

  return (
    <div style={{ maxWidth: 720 }}>
      <h1>Meus dados</h1>

      <section className="agenda-section" aria-labelledby="dados-titulo">
        <h2 id="dados-titulo">Dados pessoais</h2>
        <form onSubmit={salvarDados} noValidate>
          <Field label="nome" required error={edicao && erros.nome}>
            <input type="text" autoComplete="name" maxLength={120} value={form.nome} onChange={mudar('nome')} />
          </Field>
          <Field label="e-mail" required error={edicao && erros.email}>
            <input type="email" autoComplete="email" value={form.email} onChange={mudar('email')} />
          </Field>
          <Field label="telefone" required error={edicao && erros.telefone}>
            <input type="tel" inputMode="tel" autoComplete="tel" placeholder="(62) 90000-0000" value={form.telefone} onChange={mudar('telefone')} />
          </Field>
          <Button type="submit" loading={salvandoDados} disabled={!alterado || Object.keys(erros).length > 0}>Salvar dados</Button>
        </form>
      </section>

      <section className="agenda-section" aria-labelledby="senha-titulo">
        <h2 id="senha-titulo">Trocar senha</h2>
        <form onSubmit={trocarSenha}>
          <Field label="senha atual">
            <PasswordInput autoComplete="current-password" value={senha.atual} onChange={(e) => setSenha((s) => ({ ...s, atual: e.target.value }))} />
          </Field>
          <Field label="nova senha" hint="mínimo de 8 caracteres">
            <PasswordInput autoComplete="new-password" value={senha.nova} onChange={(e) => setSenha((s) => ({ ...s, nova: e.target.value }))} />
          </Field>
          <Button type="submit" loading={salvandoSenha} disabled={!senha.atual || senha.nova.length < 8}>Trocar senha</Button>
        </form>
      </section>

      <section className="agenda-section" aria-labelledby="excluir-titulo">
        <h2 id="excluir-titulo">Excluir conta</h2>
        <p className="hint">Esta ação não pode ser desfeita.</p>
        <Button variant="danger-outline" onClick={() => setConfirmarExclusao(true)}>Excluir minha conta</Button>
      </section>

      {confirmarExclusao && (
        <ConfirmDialog
          title="Excluir conta?" danger requirePassword confirmLabel="Excluir conta"
          message="Sua conta será excluída e você sairá do sistema. Esta ação não pode ser desfeita."
          onClose={() => setConfirmarExclusao(false)} onConfirm={excluirConta}
        />
      )}
    </div>
  )
}
