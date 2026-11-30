package com.kickstarter.viewmodels

import com.kickstarter.KSRobolectricTestCase
import com.kickstarter.UpdateUserCurrencyMutation
import com.kickstarter.libs.Environment
import com.kickstarter.libs.utils.extensions.addToDisposable
import com.kickstarter.mock.services.MockApolloClientV2
import com.kickstarter.models.UserPrivacy
import com.kickstarter.type.CurrencyCode
import com.kickstarter.viewmodels.AccountViewModel.AccountViewModel
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subscribers.TestSubscriber
import org.junit.After
import org.junit.Test

class AccountViewModelTest : KSRobolectricTestCase() {

    private lateinit var vm: AccountViewModel

    private val chosenCurrency = TestSubscriber<String>()
    private val error = TestSubscriber<String>()
    private val success = TestSubscriber<String>()

    private val disposables = CompositeDisposable()

    @After
    fun cleanUp() {
        disposables.clear()
    }
    private fun setUpEnvironment(environment: Environment) {
        this.vm = AccountViewModel(environment)

        this.vm.outputs.chosenCurrency().subscribe { this.chosenCurrency.onNext(it) }.addToDisposable(disposables)
        this.vm.outputs.error().subscribe { this.error.onNext(it) }.addToDisposable(disposables)
        this.vm.outputs.success().subscribe { this.success.onNext(it) }.addToDisposable(disposables)
    }

    @Test
    fun testUserCurrency() {
        setUpEnvironment(
            environment().toBuilder().apolloClientV2(object : MockApolloClientV2() {
                override fun userPrivacy(): Observable<UserPrivacy> {
                    return Observable.just(
                        UserPrivacy("", "", true, true, true, true, "MXN")
                    )
                }
            }).build()
        )

        this.chosenCurrency.assertValue("MXN")
    }

    @Test
    fun testChosenCurrencyMutation() {
        setUpEnvironment(
            environment().toBuilder().apolloClientV2(object : MockApolloClientV2() {
                override fun userPrivacy(): Observable<UserPrivacy> {
                    return Observable.just(
                        UserPrivacy("", "r@ksr.com", true, true, true, true, "USD")
                    )
                }

                override fun updateUserCurrencyPreference(currency: CurrencyCode): Observable<UpdateUserCurrencyMutation.Data> {
                    return Observable.just(
                        UpdateUserCurrencyMutation.Data(
                            UpdateUserCurrencyMutation
                                .UpdateUserProfile(UpdateUserCurrencyMutation.User(currency.rawValue))
                        )
                    )
                }
            }).build()
        )

        this.chosenCurrency.assertValue("USD")
        this.vm.inputs.onSelectedCurrency(CurrencyCode.AUD)
        this.chosenCurrency.assertValues("USD", CurrencyCode.AUD.rawValue)
        this.success.assertValue(CurrencyCode.AUD.rawValue)
        this.vm.inputs.onSelectedCurrency(CurrencyCode.AUD)
        this.chosenCurrency.assertValues("USD", CurrencyCode.AUD.rawValue)
    }
}
