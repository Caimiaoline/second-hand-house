const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({

  transpileDependencies: true,

  lintOnSave: false,

configureWebpack: {

    resolve: { extensions: ["*", ".js", ".jsx", ".vue", ".ts", ".tsx", ".json"] },

    module: {

        rules: [

            {

                test: /\.tsx?$/,

                loader: 'ts-loader',

                exclude: /node_modules/,

                options: {

                    appendTsSuffixTo: [/\.vue$/],

                    transpileOnly:true

                }

            }

        ]

    }

}

})