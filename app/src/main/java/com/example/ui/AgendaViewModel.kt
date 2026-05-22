package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AgendaViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = AgendaRepository(db.appointmentDao(), db.automationTemplateDao())

    // UI state for navigation
    private val _currentScreen = MutableStateFlow(Screen.Dashboard)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Database Flows
    val appointments: StateFlow<List<Appointment>> = repository.allAppointments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val templates: StateFlow<List<AutomationTemplate>> = repository.allTemplates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Billing toggle (true = Anual with 20% discount, false = Mensal)
    private val _isAnnual = MutableStateFlow(true)
    val isAnnual: StateFlow<Boolean> = _isAnnual.asStateFlow()

    // Test send modal states
    private val _isSendModalOpen = MutableStateFlow(false)
    val isSendModalOpen: StateFlow<Boolean> = _isSendModalOpen.asStateFlow()

    private val _testSendingStatus = MutableStateFlow(TestSendStatus.Idle)
    val testSendingStatus: StateFlow<TestSendStatus> = _testSendingStatus.asStateFlow()

    fun setScreen(screen: Screen) {
        _currentScreen.value = screen
    }

    fun toggleBillingPeriod() {
        _isAnnual.value = !_isAnnual.value
    }

    fun openSendModal() {
        _isSendModalOpen.value = true
        _testSendingStatus.value = TestSendStatus.Idle
    }

    fun closeSendModal() {
        _isSendModalOpen.value = false
    }

    fun simulateSendWhatsApp(clientPhone: String, templateId: String) {
        viewModelScope.launch {
            _testSendingStatus.value = TestSendStatus.Sending
            // Simulate API request delay
            kotlinx.coroutines.delay(1800)
            _testSendingStatus.value = TestSendStatus.Sent
            kotlinx.coroutines.delay(1500)
            _isSendModalOpen.value = false
            _testSendingStatus.value = TestSendStatus.Idle
        }
    }

    // Appointment actions
    fun addAppointment(name: String, service: String, date: String, time: String, professional: String = "Prof. Cláudio") {
        viewModelScope.launch {
            repository.insertAppointment(
                Appointment(
                    clientName = name,
                    serviceName = service,
                    dateStr = date,
                    timeStr = time,
                    status = "Pendente",
                    professional = professional
                )
            )
        }
    }

    fun updateAppointmentStatus(appointment: Appointment, newStatus: String) {
        viewModelScope.launch {
            repository.updateAppointment(appointment.copy(status = newStatus))
        }
    }

    fun deleteAppointment(appointment: Appointment) {
        viewModelScope.launch {
            repository.deleteAppointment(appointment)
        }
    }

    // Template actions
    fun toggleTemplate(template: AutomationTemplate) {
        viewModelScope.launch {
            repository.updateTemplate(template.copy(isEnabled = !template.isEnabled))
        }
    }

    fun updateTemplateText(templateId: String, newText: String) {
        viewModelScope.launch {
            val tList = templates.value
            val match = tList.find { it.id == templateId }
            if (match != null) {
                repository.updateTemplate(match.copy(messageText = newText))
            }
        }
    }

    // Predecorated SaaS Playbook sections
    val playbookSections: List<PlaybookChapter> = listOf(
        PlaybookChapter(
            id = 1,
            title = "PARTE 1 — MVP",
            subtitle = "Funcionalidades Essenciais do Agendador de WhatsApp",
            summary = "Lance rápido com foco absoluto em solucionar uma dor real de pequenos comerciantes e profissionais locais de forma simples.",
            details = listOf(
                "1. Funcionalidades Essenciais do MVP:\n" +
                        "• Cadastro simples de profissional/estabelecimento com horários de funcionamento.\n" +
                        "• Criação rápida de agendamento interno ou link público simples para cliente agendar só inserindo nome, telefone e serviço.\n" +
                        "• Envio inteligente de lembretes automáticos no WhatsApp: Lembrete de Envio Imediato (Confirmação), Lembrete de 24h Antes (com resposta facilitada) e Lembrete de 1h Antes.\n" +
                        "• Botão de Confirmação Rápida integrado (clique no link e já atualiza no dashboard do profissional).",
                "2. O que NÃO construir no início (Evite Overengineering):\n" +
                        "• NÃO crie painel multi-atendente avançado ou dashboards complexos com analytics pesados.\n" +
                        "• NÃO gaste tempo integrando gateways de pagamento nativos ou inteligência artificial faladora estilo chatbot demorado.\n" +
                        "• NÃO tente integrar com dezenas de calendários externos (Google Calendar, Outlook) no dia 1—use um banco local limpo.",
                "3. Jornada Completa do Usuário:\n" +
                        "• Descobrimento -> Acessa a Landing Page limpa e direta.\n" +
                        "• Ativação -> Faz login ou teste grátis, escreve seus serviços e preços.\n" +
                        "• Conexão -> Escaneia o código QR do WhatsApp (via integração no-code de celular).\n" +
                        "• Uso -> Lança seus agendamentos no sistema. O sistema cuida dos envios. O cliente do micro SaaS vê a taxa de faltas despencar e o faturamento subir.",
                "4. Diferencial Competitivo Ideal:\n" +
                        "• Foco em 'Zero Atrito'. Enquanto sistemas como RD Station e HubSpot são caros, complexos e burocráticos, o AgendaZap é instalado, pareado com o celular e funcionando em apenas 10 minutos por um preço justo.",
                "5. Nicho mais fácil para validar primeiro:\n" +
                        "• Salões de beleza, estéticas e clínicas de depilação/dentistas locais. Eles dependem crucialmente de horários agendados e sofrem perdas constantes com faltas sem aviso prévio.",
                "6. Como lançar em até 7 dias:\n" +
                        "• Monte uma Landing Page direta (use nossa estrutura abaixo).\n" +
                        "• Ofereça uma demonstração ou teste grátis de 7 dias.\n" +
                        "• Vá a pé, ou faça disparos focados em comércios locais do seu bairro pelo Instagram ou WhatsApp oferecendo a solução para o problema de faltas deles."
            )
        ),
        PlaybookChapter(
            id = 2,
            title = "PARTE 2 — AUTOMAÇÕES",
            subtitle = "Fluxos de Mensagens e Regras Pragmáticas de Negócio",
            summary = "Desenvolva scripts que convertam clientes, evitem faltas de última hora e recuperem quem não aparece há tempo.",
            details = listOf(
                "1. Fluxo de Confirmação (Disparo Imediato ao agendar):\n" +
                        "• Gatilho: Cadastro de agendamento pelo profissional ou link público.\n" +
                        "• Mensagem: 'Olá {{nome_cliente}}! Seu agendamento para {{data}} às {{hora}} no {{nome_empresa}} foi confirmado com sucesso. Te esperamos por lá!'" +
                        "\n• Ação: Altera o status da agenda para 'Pendente de Confirmação'.",
                "2. Fluxo de Lembrete 24 horas antes (O grande divisor de águas):\n" +
                        "• Gatilho: 24 horas exatas antes do horário agendado.\n" +
                        "• Mensagem: 'Oi {{nome_cliente}}! Passando para te lembrar do seu horário amanhã às {{hora}}. Confirmado? Clique no link abaixo para nos avisar: {{link_confirmacao}} ou responda com 'SIM'.'\n" +
                        "• Lógica de Negócio: Se o cliente clicar no link ou responder 'SIM', o sistema muda o status para 'Confirmado'. Caso contrário, o profissional é alertado.",
                "3. Fluxo de Lembrete de Emergência (1 hora antes):\n" +
                        "• Gatilho: 1 hora antes do horário do atendimento.\n" +
                        "• Mensagem: 'Olá! Seu horário é daqui a pouco, às {{hora}}. Já estamos com tudo pronto te esperando por aqui! Se atrasar ou precisar reagendar, entre em contato imediatamente.'",
                "4. Fluxo pós-atendimento (Follow-up e Avaliação):\n" +
                        "• Gatilho: 4 horas após o fim estimado do atendimento.\n" +
                        "• Mensagem: 'Foi ótimo te atender hoje, {{nome_cliente}}! Como foi sua experiência? Se puder nos avaliar, nos ajuda muito: {{link_avaliacao}}'\n" +
                        "• Objetivo: Coletar prova social instantânea no Google Meu Negócio do cliente.",
                "5. Fluxo de Recuperação de Clientes Sumidos (Win-back):\n" +
                        "• Gatilho: 30 ou 45 dias sem nenhum agendamento registrado.\n" +
                        "• Mensagem: 'Olá {{nome_cliente}}! Sentimos sua falta por aqui no {{nome_empresa}}. Que tal agendar seu retorno essa semana? Use o link de agendamento rápido: {{link_agendador}}'"
            )
        ),
        PlaybookChapter(
            id = 3,
            title = "PARTE 3 — LANDING PAGE",
            subtitle = "Copywriting de Alta Conversão para Pequenos Empresários",
            summary = "Aprenda a estruturar uma página que fala diretamente da dor principal do cliente: o prejuízo da perda de horários.",
            details = listOf(
                "1. Headline Principal (Ultra Direta):\n" +
                        "• 'Pare de perder dinheiro com horários vazios no seu WhatsApp.'",
                "2. Subheadline (Promessa de valor claro):\n" +
                        "• 'Automatize lembretes, confirmações e pós-vendas no aparelho que você já usa. Reduza faltas em até 40% imediatamente sem contratar secretárias.'",
                "3. Os 3 Benefícios Críticos:\n" +
                        "• Recupere as horas extras: Em vez de digitar manualmente, coloque no piloto automático.\n" +
                        "• Confirmação Simples: O cliente confirma clicando em 1 botão na mensagem. Respostas limpas direto na sua grade.\n" +
                        "• Sem Assinatura de API Oficial Cara: Instalação rápida conectando seu próprio número de celular de forma simples.",
                "4. Estrutura Proposta para a Landing Page:\n" +
                        "• Seção 1: Dobra Principal (Headline, Subheadline, Mockup do App, CTA visível).\n" +
                        "• Seção 2: Apresentação da Dor ('A cadeira vazia custa caro' - tabela mostrando o cálculo de perda financeira anual).\n" +
                        "• Seção 3: Como AgendaZap resolve o problema em 3 passos fáceis (Cadastra -> Conecta Zap -> Recebe Confirmações).\n" +
                        "• Seção 4: Seção de Planos e Preços com comparador fácil.\n" +
                        "• Seção 5: Prova Social / Depoimentos de empreendedores locais.\n" +
                        "• Seção 6: FAQ desmistificando medos (bloqueio de número, facilidade de uso, sem contrato de fidelidade).",
                "5. CTA Ideal:\n" +
                        "• 'Quero Começar Grátis e Reduzir Faltas Hoje'"
            )
        ),
        PlaybookChapter(
            id = 4,
            title = "PARTE 4 — VENDAS",
            subtitle = "Como Conseguir seus Primeiros 10 Clientes Pagantes",
            summary = "Abordagens práticas sem reuniões longas ou vendas corporativas demoradas. Rápido e face-to-face.",
            details = listOf(
                "1. Estratégia dos Primeiros 10 Clientes:\n" +
                        "• Esqueça anúncios pagos ou SEO complexo no início. Os primeiros clientes vêm do esforço de prospecção manual ativa no seu nicho local.",
                "2. Método 'Instagram Direct' para Clínicas e Estéticas:\n" +
                        "• Pesquise hashtags do seu bairro ou cidade (ex: #esteticaBairro, #barbeariaBairro).\n" +
                        "• Filtre marcas que postam ativamente, mas parecem gerenciar agendamentos via direct de forma manual e atrasada.\n" +
                        "• Script de Envio: 'Oi pessoal, tudo bem? Vejo que o trabalho de vocês é de altíssima qualidade. Vocês sofrem às vezes com clientes reservando horários e esquecendo de aparecer? Criei uma ferramenta simples de WhatsApp para comércios locais que envia lembretes automáticos e reduz faltas em até 40%. Liberei 7 dias grátis para negócios parceiros da nossa região. Toparia testar de graça sem compromisso?'",
                "3. Script de Prospecção Local Presencial (A arma secreta):\n" +
                        "• Vista uma roupa apresentável, vá ao salão ou estética favorita, peça um café ou marque um serviço mais barato (ex: lavar cabelo ou fazer a barba).\n" +
                        "• Puxe assunto natural com o dono: 'Cara, o movimento de vocês é excelente. Mas aposto que vira e mexe tem alguém que agenda e dá bolo, né? O que vocês fazem quando isso acontece?'\n" +
                        "• Abra seu celular na hora e mostre a tela do AgendaZap: 'Eu sou desenvolvedor e montei um sistema exato para consertar isso. O cliente recebe esse lembrete e confirma clidando em um botão. Posso cadastrar sua clínica aqui agora e te dar 15 dias de teste? Eu mesmo configuro tudo no seu próprio número para você ver o resultado acontecer esta semana.'",
                "4. Regra de Ouro: Nada de Reuniões Longas:\n" +
                        "• Comerciantes não têm tempo de fazer reuniões no Zoom ou ler propostas em PDF de 30 páginas. Mostre o sistema funcionando no celular na hora e faça a ativação ali mesmo. Feche a venda no WhatsApp direto com o link de checkout."
            )
        ),
        PlaybookChapter(
            id = 5,
            title = "PARTE 5 — MONETIZAÇÃO",
            subtitle = "Preços, Planos Recorrentes e Retenção de Clientes",
            summary = "Crie uma barreira de saída baixa com preços atrativos, use diferenciação por limites e garanta a recorrência do SaaS.",
            details = listOf(
                "1. Modelo de Preço Proposto (Fácil Aceitação):\n" +
                        "• Plano Starter: R$ 59/mês (ou R$ 49/mês no plano anual). Ideal para autônomos que estão começando.\n" +
                        "• Plano Pro (Mais Recomendado): R$ 119/mês (ou R$ 97/mês no plano anual). Ideal para salões/clínicas com até 3 profissionais.\n" +
                        "• Plano Premium (Enterprise Local): R$ 247/mês (ou R$ 197/mês no plano anual). Ideal para clínicas maiores e franquias multiprofissionais.",
                "2. Diferenciação de Atributos:\n" +
                        "• Divida os planos por limite de agendamentos por mês (ex: 100 agendamentos no Starter), número de cadeiras ou profissionais cadastrados, e módulos adicionais como campanhas de IA ou relatórios de ROI automáticos.",
                "3. Estratégia de Teste Grátis:\n" +
                        "• Sempre ofereça 7 dias inteiramente grátis de forma facilitada. Não peça cartão de crédito para ativar o trial de pequenos lojistas. Quando eles verem o primeiro cliente recebendo e confirmando pelo sistema, eles ficam viciados no valor do produto.",
                "4. Upsells fáceis para aumentar LTV:\n" +
                        "• Venda disparo em lote focado em campanhas festivas (Dia dos Namorados, Black Friday) com textos pré-prontos no WhatsApp por uma taxa fixa adicional de créditos de mensagem.",
                "5. Estratégia de Retenção:\n" +
                        "• Todo fim de mês envie um relatório customizado por WhatsApp ao dono do negócio: 'Olá {{dono}}! Este mês, o AgendaZap bloqueou 14 possíveis faltas no seu salão, salvando cerca de R$ 1.120,00 de faturamento estimado para você. Obrigado pela confiança!'"
            )
        ),
        PlaybookChapter(
            id = 6,
            title = "PARTE 6 — TECNOLOGIA",
            subtitle = "Stack de Desenvolvimento Simples, Veloz e Econômica",
            summary = "Como programar seu SaaS de forma barata utilizando arquiteturas que você domina, focando em velocidade de entrega.",
            details = listOf(
                "1. Stack Recomendada (Simples, barata e testada no mercado):\n" +
                        "• Frontend: HTML5 simples, CSS com TailwindCSS (altamente responsivo e limpo para dashboards de celular) e JS Vanilla or Alpine.js.\n" +
                        "• Backend: PHP (com Laravel para agilidade extrema em autenticação, banco de dados e filas de conexões, ou PHP estruturado super otimizado para microsserviços rápidos).\n" +
                        "• Banco de Dados: MySQL ou PostgreSQL (super leve, estável e disponível em qualquer servidor básico).\n" +
                        "• Hospedagem: VPS inicial confiável (DigitalOcean, Hetzner, Vultr ou Cloudways). Um plano simples de US$ 5/mês aguenta perfeitamente mais de 100 pequenos salões.",
                "2. API para Conexão de WhatsApp:\n" +
                        "• Esqueça a API Oficial do Meta Cloud (Cloud API) para pequenos negócios—ela é extremamente burocrática, exige aprovação de templates, tem tarifas caras por conversa e assusta pequenos autônomos.\n" +
                        "• Utilize APIs baseadas em Baileys / Puppeteer, que são robustas e emulam a conexão web simples escaneando o QR Code do usuário:\n" +
                        "  * Z-API (Solução brasileira consolidada com excelente suporte).\n" +
                        "  * Evolution API (Excelente stack open-source baseada em Node.js e Baileys, ideal para você instalar seu próprio servidor de APIs no VPS sem custos de licença mensal).\n" +
                        "  * Baileys (Código puro Node se quiser autonomia total).",
                "3. Como escalar sem equipe grande:\n" +
                        "• Use gerenciadores de fila do Laravel (Horizon/Redis) para distribuir o envio de lembretes, evitando gargalos e bloqueios de conexões. Automatize o onboarding do usuário para que ele consiga escanear o QR Code dele sozinho, sem precisar do seu suporte manual."
            )
        ),
        PlaybookChapter(
            id = 7,
            title = "PARTE 7 — ROADMAP DE EXECUÇÃO",
            subtitle = "Plano Pragmático de 30 a 90 Dias",
            summary = "Um cronograma de batalha dia-a-dia do Dia 1 ao Dia 90. Cumpra metas de receita recorrente sem hesitar.",
            details = listOf(
                "1. Dia 1 ao Dia 7 (Foco: Landing Page e Validação Manual):\n" +
                        "• Crie a Landing Page de conversão com formulário de cadastro simplificado.\n" +
                        "• Aborde pessoalmente os primeiros 20 estabelecimentos locais de beleza ou saúde no seu bairro.\n" +
                        "• Consiga pelo menos 3 a 5 usuários de teste grátis inicial de forma manual (mesmo que você precise agendar as mensagens no seu próprio celular à mão para provar o valor do projeto no dia 1).",
                "2. Dia 8 ao Dia 30 (Foco: Core Product e Conexão de WhatsApp):\n" +
                        "• Finalize o sistema de agendamento em PHP/Laravel pareado com um serviço open-source de API do WhatsApp (ex: Evolution API).\n" +
                        "• Ative os usuários de teste de forma automatizada. Garanta que as mensagens cheguem pontualmente 24h e 1h antes.\n" +
                        "• Objetivo: Fechar os primeiros 10 clientes pagantes ao fim dos testes grátis (R$ 970/mês em MRR).",
                "3. Dia 31 ao Dia 90 (Foco: Crescimento Orgânico e Upsell):\n" +
                        "• Crie um mecanismo de indicação viral na plataforma ('Indique um amigo profissional e ganhe 1 mês grátis').\n" +
                        "• Otimize a interface de dashboard mobile para facilitar o uso no andamento de dias ocupados.\n" +
                        "• Comece a oferecer pequenos complementos pagos (créditos extras de SMS de fallback ou campanhas de marketing inteligente via WhatsApp).\n" +
                        "• Meta de MRR ao fim de 90 dias: 50 clientes pagantes ativos (MRR: ~R$ 5.000/mês)."
            )
        ),
        PlaybookChapter(
            id = 8,
            title = "PARTE 8 — ANÁLISE DE CONCORRÊNCIA",
            subtitle = "Como Competir e Vencer os Gigantes Sendo Pequeno",
            summary = "Descubra as brechas ocultas de sistemas caros e como a extrema simplicidade e preço competitivo são suas maiores armas.",
            details = listOf(
                "1. ManyChat:\n" +
                        "• Fraqueza: Altamente focado em chatbots de vendas/leads e campanhas de Instagram. Difícil de configurar para prestadores de serviço locais que querem apenas uma agenda limpa. Exige a API Oficial do Meta WhatsApp, o que encarece e burocratiza o processo.\n" +
                        "• Sua Diferenciação: AgendaZap é 100% focado no agendamento, sem necessidade de construir fluxogramas complicados de blocos.",
                "2. RD Station / HubSpot:\n" +
                        "• Fraqueza: CRMs corporativos gigantes e extremamente caros voltados para marketing B2B de grandes empresas. Curva de aprendizado enorme para pequenos profissionais.\n" +
                        "• Sua Diferenciação: AgendaZap resolve apenas 1 problema (faltas) em 1 canal (WhatsApp) por uma fração do preço e sem necessidade de treinamento de equipe.",
                "3. Z-API / Plataformas Genéricas de API:\n" +
                        "• Fraqueza: São infraestruturas genéricas para programadores, não soluções finais simplificadas de agendamento prontas para o dono do comércio usar.\n" +
                        "• Sua Diferenciação: AgendaZap empacota a API em uma interface de grade visual linda, onde o usuário final não escreve uma única linha de código e faz tudo de forma visual.",
                "4. Como Competir Sendo Micro:\n" +
                        "• Atendimento humano extremamente rápido. Vá até o cliente, dê suporte via WhatsApp ágil e ajude-o na primeira configuração. Para um pequeno salão do bairro, ter o número interno do dono do SaaS no WhatsApp deles para tirar dúvidas gera um nível de valor e fidelidade inquebrável."
            )
        ),
        PlaybookChapter(
            id = 9,
            title = "PARTE 9 — INTELIGÊNCIA ARTIFICIAL",
            subtitle = "Aplicações de IA Realistas no WhatsApp para Micro SaaS",
            summary = "Evite modismos caros e incorpore recursos de IA de baixíssimo custo e altíssimo valor percebido pelo cliente final.",
            details = listOf(
                "1. Resposta Automática Inteligente a Confirmações:\n" +
                        "• Em vez de exigir apenas links ou comandos numéricos rígidos, integre uma chamada rápida de IA (modelo Gemini ou mais leve) para interpretar respostas em linguagem natural no WhatsApp do cliente.\n" +
                        "• Exemplo de resposta do cliente final: 'Vou sim, por favor guarde minha vaga!' ou 'Bah, me atrasei, posso ir 30 minutos depois?'\n" +
                        "• Ação de IA no Micro SaaS: Classifica a entrada como: 'CONFIRMED' ou 'RETRY' e envia um alerta limpo com o resumo traduzido ao profissional.",
                "2. IA para Recuperação de Clientes Sumidos:\n" +
                        "• Analisa o histórico de serviços do cliente e escreve uma oferta de retorno ultra-personalizada.\n" +
                        "• Exemplo: 'Oi Mariana! Notamos que faz 32 dias do seu último serviço de Coloração Conosco. Que tal dar um retoque no seu visual para o fim de semana? Temos duas vagas restantes nesta quinta-feira.'",
                "3. Resumo Diário Inteligente para o Dono do Negócio:\n" +
                        "• Todas as noites a IA lê as mensagens ocorridas e envia um relatório pelo WhatsApp ao profissional:\n" +
                        "  * 'AgendaZap AI Report: Hoje tivemos 18 confirmados automáticos, 2 reagendamentos e interpretamos um aviso de atraso de 15 minutos da Mariana. O ROI estimado poupado de faltas hoje foi de R$ 240,00.'"
            )
        ),
        PlaybookChapter(
            id = 10,
            title = "PARTE 10 — EXECUÇÃO PRAGMÁTICA",
            subtitle = "Conselhos de um Fundador de Startups micro SaaS",
            summary = "Pare de planejar e comece a testar. Velocidade de execução e validação da dor real são tudo.",
            details = listOf(
                "1. Venda o produto antes de escrevê-lo:\n" +
                        "• A melhor forma de validar uma ideia é recebendo pagamentos de sinal. Se os lojistas do bairro pagarem um adiantamento de R$ 20 pelo primeiro mês de teste, você tem um negócio validado. Caso contrário, repense a copy ou a mecânica de dor do produto.",
                "2. Use as ferramentas já prontas:\n" +
                        "• Não reinvente a roda. Use Laravel para o painel administrativo, Tailwind para as visualizações responsivas rápidas, e instale uma API pronta (como a Evolution API) no seu próprio servidor Docker. O cliente não quer saber se o seu banco é inovador; ele quer ver os lembretes chegando no WhatsApp do cliente dele de forma estável.",
                "3. Mantenha os custos operacionais perto de R$ 0:\n" +
                        "• O poder do micro SaaS está na margem de lucro gigante. Mantenha o servidor no VPS barato, use APIs estáveis e use nossa interface para encantar o cliente. Lance rápido, erre rápido e fature recorrente!"
            )
        )
    )
}

enum class Screen {
    Dashboard,
    Automations,
    Plans,
    SaaSSkillGuide
}

enum class TestSendStatus {
    Idle,
    Sending,
    Sent
}

data class PlaybookChapter(
    val id: Int,
    val title: String,
    val subtitle: String,
    val summary: String,
    val details: List<String>
)
