package com.ilogic.microservices.auth.model.wrapper;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import com.ilogic.microservices.auth.model.payment.PaymentTransaction;
import com.ilogic.microservices.auth.util.DateUtil;

public class FinanceTransactionWrapper {
	private Date financeDate;
	
	private List<PaymentTransaction> transactions;
	
	public FinanceTransactionWrapper(
			Date financeDate) {
		this.setFinanceDate(financeDate);
		transactions = new ArrayList<PaymentTransaction>();
	}

	public Date getFinanceDate() {
		return financeDate;
	}
	public void setFinanceDate(Date financeDate) {
		this.financeDate = financeDate;
	}
	public List<PaymentTransaction> getTransactions() {
		return transactions;
	}
	public void setTransactions(List<PaymentTransaction> transactions) {
		this.transactions = transactions;
	}
	public void addTransaction(PaymentTransaction trans) {
		this.transactions.add(trans);
	}
	
	public static List<FinanceTransactionWrapper> wrapData(List<PaymentTransaction> transList) {
		List<FinanceTransactionWrapper> retList = new ArrayList<FinanceTransactionWrapper>();
		if ((transList != null) && (transList.size() > 0)) {
			Date tmp = transList.get(0).getTradeDate();
			FinanceTransactionWrapper wrp = new FinanceTransactionWrapper(tmp);
			for (PaymentTransaction trans: transList) {
				if (!DateUtil.isSameDay(tmp, trans.getTradeDate())) {
					retList.add(wrp);
					tmp = trans.getTradeDate();
					wrp = new FinanceTransactionWrapper(tmp);					
				}
				wrp.addTransaction(trans);
			}
			retList.add(wrp);
		}
		return retList;
	}
}
