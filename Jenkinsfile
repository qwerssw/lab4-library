pipeline {
    agent any

    parameters {
        choice(
            name: 'ENVIRONMENT',
            choices: ['dev', 'test'],
            description: 'Окружение для проверки конфигурации (dev или test)'
        )
    }

    stages {
        stage('Build') {
            steps {
                echo 'Компиляция проекта...'
                sh '/opt/homebrew/bin/mvn compile'
            }
        }

        stage('Static Analysis') {
            steps {
                echo 'Запуск статического анализа Checkstyle...'
                sh '/opt/homebrew/bin/mvn checkstyle:check'
            }
        }

        stage('Test') {
            steps {
                echo 'Запуск тестов...'
                sh '/opt/homebrew/bin/mvn test'
            }
        }

        stage('Show Dependencies') {
            steps {
                echo 'Вывод дерева зависимостей Maven...'
                sh '/opt/homebrew/bin/mvn dependency:tree'
            }
        }

        stage('Check Config') {
            steps {
                echo "Проверка конфигурации для окружения: ${params.ENVIRONMENT}"
                withCredentials([
                    string(credentialsId: 'renewal-secret',
                           variable: 'RENEWAL_SECRET')
                ]) {
                    sh """
                        /opt/homebrew/bin/mvn exec:java \
                            -Dexec.mainClass=Main \
                            -Dapp.config=config/${params.ENVIRONMENT}.properties \
                            -Ddemo.skip.sleep=true
                    """
                }
            }
        }

        stage('Package') {
            steps {
                echo 'Создание JAR-файла...'
                sh '/opt/homebrew/bin/mvn package -DskipTests'
            }
        }
    }
}